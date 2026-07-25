package com.example.article_management.mapper;

import com.example.article_management.dto.request.UserCreationReq;
import com.example.article_management.dto.request.UserUpdateReq;
import com.example.article_management.dto.response.UserResponse;
import com.example.article_management.entity.Role;
import com.example.article_management.entity.User;
import com.example.article_management.enums.Status;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "role", source = "roleId", qualifiedByName = "mapRole")
    User toUser(UserCreationReq request);

    @Mapping(target = "role", source = "role" , qualifiedByName = "mapRoleToString")
    UserResponse toUserResponse(User user);

    @Mapping(target = "role",source = "roleId",qualifiedByName = "mapRole")
    void updateUser(@MappingTarget User user , UserUpdateReq request);

    default void updateStatus(@MappingTarget User user, String status){
        if (status!=null){
            user.setStatus(Status.valueOf(status));
        }
    }

    @Named("mapRole")
    default Role mapRoleIdToRole(UUID roleId) {
        if (roleId == null) return null;
        Role role = new Role();
        role.setId(roleId);
        return role;
    }

    @Named("mapRoleToString")
    default String mapRoleToString(Role role){
        if (role == null){
            return null;
        }
        return role.getName();
    }

}
