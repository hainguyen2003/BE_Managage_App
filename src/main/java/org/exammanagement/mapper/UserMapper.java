package org.exammanagement.mapper;

import org.exammanagement.dto.UserDto;
import org.exammanagement.request.CreateUserRequest;
import org.exammanagement.request.UpdateUserRequest;
import org.exammanagement.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "password",ignore = true)
    @Mapping(target = "role",ignore = true)
    User toUpdateUser(UpdateUserRequest userRequest);

    @Mapping(target = "password",ignore = true)
    @Mapping(target = "role",ignore = true)
    User toCreateUser(CreateUserRequest userRequest);

    //@Mapping(target = "role",ignore = true)
    @Mapping(target = "balance", source = "balance")
    UserDto toUserDto(User user);
}
