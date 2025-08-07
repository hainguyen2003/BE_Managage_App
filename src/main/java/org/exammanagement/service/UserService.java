package org.exammanagement.service;


import org.exammanagement.dto.UserDto;
import org.exammanagement.model.User;
import org.exammanagement.repository.CustomUserQuery;
import org.exammanagement.request.CreateUserRequest;
import org.exammanagement.request.UpdateUserRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface UserService {
    Page<User> getAllUser(CustomUserQuery.UserFilterParam param, PageRequest pageRequest);
    UserDto selectUserByEmail(String email);
    UserDto selectUserById(Long id);
    void changeAvatar(String email, byte[] fileBytes);

    UserDto createUser(CreateUserRequest request);
    UserDto updateUser(UpdateUserRequest request);

    void deleteUser(Long id);
    List<UserDto> deleteAllIdUsers(List<Long> ids);
}
