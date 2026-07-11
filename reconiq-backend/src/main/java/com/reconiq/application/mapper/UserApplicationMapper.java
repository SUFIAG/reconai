package com.reconiq.application.mapper;

import com.reconiq.application.dto.OrganizationDTO;
import com.reconiq.application.dto.UserDTO;
import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.model.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * User application mapper
 */
@Mapper(componentModel = "spring")
public interface UserApplicationMapper {

    default UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId().getValue())
                .organizationId(user.getOrganizationId().getValue())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .profilePictureUrl(user.getProfilePictureUrl())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .build();
    }

    default List<UserDTO> toDTOList(List<User> users) {
        if (users == null) {
            return List.of();
        }
        return users.stream()
                .map(this::toDTO)
                .toList();
    }

    @Mapping(target = "id", expression = "java(org.getId().getValue())")
    OrganizationDTO toDTO(Organization org);

    default List<OrganizationDTO> toOrgDTOList(List<Organization> organizations) {
        if (organizations == null) {
            return List.of();
        }
        return organizations.stream()
                .map(this::toDTO)
                .toList();
    }
}

