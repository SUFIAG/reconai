package com.reconiq.adapters.security;

import com.reconiq.ports.output.UserRepositoryPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter
 * Intercepts requests and validates JWT tokens
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepositoryPort userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            String token = extractToken(request);

            if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String email = jwtTokenProvider.extractUsername(token);
                String userId = jwtTokenProvider.extractUserId(token);
                String role = jwtTokenProvider.extractRole(token);

                if (jwtTokenProvider.validateToken(token, email)) {
                    // Create authentication token
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication in security context
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // Add user info to request attributes
                    request.setAttribute("userId", userId);
                    request.setAttribute("email", email);
                    request.setAttribute("role", role);

                    String orgIdStr = jwtTokenProvider.extractOrganizationId(token);
                    Long organizationId = 1L;  // Default to org 1 for MVP

                    if (orgIdStr != null) {
                        try {
                            organizationId = Long.parseLong(orgIdStr);
                        } catch (NumberFormatException e) {
                            // If org ID is not numeric (e.g., "org-default-001"), use default
                            log.debug("Non-numeric organization ID: {}, using default org ID: 1", orgIdStr);
                            organizationId = 1L;
                        }
                    }

                    request.setAttribute("organizationId", organizationId);

                    // Set organization context for multi-tenant isolation
                    OrganizationContext.setOrganizationId(organizationId);

                    log.debug("User authenticated: {} with role: {} in org: {}", email, role, organizationId);
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication", e);
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Clear organization context after request to prevent thread pool pollution
            OrganizationContext.clear();
        }
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Skip filter for public endpoints
        return path.startsWith("/api/auth/") ||
               path.startsWith("/api/health") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/actuator");
    }
}

