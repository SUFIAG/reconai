package com.reconiq.adapters.input.rest.controller;

import com.reconiq.adapters.output.persistence.entity.ExceptionCommentEntity;
import com.reconiq.adapters.output.persistence.repository.JpaExceptionCommentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Exception Comments Controller
 * Handles CRUD operations for exception comments
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/exceptions/{exceptionId}/comments")
@RequiredArgsConstructor
@Tag(name = "Exception Comments", description = "Manage comments on reconciliation exceptions")
public class ExceptionCommentController {

    private final JpaExceptionCommentRepository commentRepository;

    @GetMapping
    @Operation(summary = "Get all comments", description = "Get all comments for an exception")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable String exceptionId) {
        log.debug("Getting comments for exception: {}", exceptionId);

        List<ExceptionCommentEntity> comments = commentRepository.findByExceptionIdOrderByCreatedAtAsc(exceptionId);
        List<CommentDTO> dtos = comments.stream()
                .map(this::toDTO)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    @Operation(summary = "Add comment", description = "Add a new comment to an exception")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable String exceptionId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        String commentedBy = authentication != null ? authentication.getName() : "system";
        log.info("Adding comment to exception {} by user {}", exceptionId, commentedBy);

        ExceptionCommentEntity comment = new ExceptionCommentEntity();
        comment.setExceptionId(exceptionId);
        comment.setCommentText(request.text());
        comment.setCommentedBy(commentedBy);
        comment.setCreatedAt(LocalDateTime.now());

        ExceptionCommentEntity saved = commentRepository.save(comment);

        log.info("Comment added successfully: {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Update comment", description = "Update an existing comment (author only)")
    public ResponseEntity<CommentDTO> updateComment(
            @PathVariable String exceptionId,
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request,
            Authentication authentication
    ) {
        String currentUser = authentication != null ? authentication.getName() : "system";
        log.info("Updating comment {} by user {}", commentId, currentUser);

        ExceptionCommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + commentId));

        // Check if user is the comment author
        if (!comment.getCommentedBy().equals(currentUser)) {
            log.warn("User {} attempted to edit comment by {}", currentUser, comment.getCommentedBy());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        comment.setCommentText(request.text());
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setEdited(true);

        ExceptionCommentEntity updated = commentRepository.save(comment);

        log.info("Comment updated successfully: {}", commentId);
        return ResponseEntity.ok(toDTO(updated));
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete comment", description = "Delete a comment (author only)")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String exceptionId,
            @PathVariable String commentId,
            Authentication authentication
    ) {
        String currentUser = authentication != null ? authentication.getName() : "system";
        log.info("Deleting comment {} by user {}", commentId, currentUser);

        ExceptionCommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found: " + commentId));

        // Check if user is the comment author
        if (!comment.getCommentedBy().equals(currentUser)) {
            log.warn("User {} attempted to delete comment by {}", currentUser, comment.getCommentedBy());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        commentRepository.delete(comment);

        log.info("Comment deleted successfully: {}", commentId);
        return ResponseEntity.noContent().build();
    }

    private CommentDTO toDTO(ExceptionCommentEntity entity) {
        return new CommentDTO(
                entity.getId(),
                entity.getExceptionId(),
                entity.getCommentText(),
                entity.getCommentedBy(),
                entity.getCreatedAt().toString(),
                entity.getUpdatedAt() != null ? entity.getUpdatedAt().toString() : null,
                entity.isEdited()
        );
    }

    public record CreateCommentRequest(@NotBlank String text) {}
    public record UpdateCommentRequest(@NotBlank String text) {}

    public record CommentDTO(
            String id,
            String exceptionId,
            String text,
            String commentedBy,
            String createdAt,
            String updatedAt,
            boolean isEdited
    ) {}
}

