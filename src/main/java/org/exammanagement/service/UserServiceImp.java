package org.exammanagement.service;

import lombok.RequiredArgsConstructor;
import org.exammanagement.dto.UserDto;
import org.exammanagement.exception.DataExistException;
import org.exammanagement.exception.MyCustomException;
import org.exammanagement.mapper.UserMapper;
import org.exammanagement.model.Role;
import org.exammanagement.model.User;
import org.exammanagement.repository.CustomUserQuery;
import org.exammanagement.repository.RoleRepository;
import org.exammanagement.repository.UserRepository;
import org.exammanagement.request.CreateUserRequest;
import org.exammanagement.request.UpdateUserRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImp implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<User> getAllUser(CustomUserQuery.UserFilterParam param, PageRequest pageRequest) {
        Specification<User> specification = CustomUserQuery.getFilterUser(param);
        return userRepository.findAll(specification, pageRequest);
    }

    @Override
    public UserDto selectUserByEmail(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            throw new DataExistException("Email không tồn tại");
        }
        return userMapper.toUserDto(userOptional.get());
    }

    @Override
    public UserDto selectUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            throw new DataExistException("Người dùng không tồn tại");
        }
        return userMapper.toUserDto(userOptional.get());
    }

    @Override
    public void changeAvatar(String email, byte[] fileBytes) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            throw new DataExistException("Email không tồn tại");
        }
        User user = userOptional.get();
        user.setB64(Base64.getEncoder().encodeToString(fileBytes));
        userRepository.saveAndFlush(user);
    }

    @Override
    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isPresent()) {
            throw new DataExistException("Email đã tồn tại");
        }

        try {
            User user = userMapper.toCreateUser(request);

            // Nếu không có roleId thì mặc định là NHANVIEN
            String roleId = request.getRoleId() != null ? request.getRoleId() : "NHANVIEN";
            user.setRole(buildRole(roleId));

            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setBlock(false); // mở khóa mặc định
            user.setBalance(0);

            return userMapper.toUserDto(userRepository.saveAndFlush(user));
        } catch (Exception e) {
            throw new MyCustomException("Có lỗi xảy ra trong quá trình thêm người dùng");
        }
    }

    @Override
    @Transactional
    public UserDto updateUser(UpdateUserRequest request) {
        Optional<User> userOptional = userRepository.findById(request.getId());
        if (!userOptional.isPresent()) {
            throw new DataExistException("Người dùng không tồn tại");
        }

        try {
            User oldUser = userOptional.get();
            User user = userMapper.toUpdateUser(request);

            // Nếu không truyền roleId thì giữ nguyên vai trò cũ
            String roleId = request.getRoleId() != null ? request.getRoleId() : oldUser.getRole().getRoleId();
            user.setRole(buildRole(roleId));

            // Giữ nguyên password cũ
            user.setPassword(oldUser.getPassword());

            return userMapper.toUserDto(userRepository.saveAndFlush(user));
        } catch (Exception e) {
            throw new MyCustomException("Có lỗi xảy ra trong quá trình cập nhật người dùng");
        }
    }

    @Override
    public void deleteUser(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            throw new DataExistException("Người dùng không tồn tại");
        }

        try {
            userRepository.deleteById(id);
        } catch (Exception e) {
            throw new MyCustomException("Có lỗi xảy ra trong quá trình xóa người dùng");
        }
    }

    @Override
    public List<UserDto> deleteAllIdUsers(List<Long> ids) {
        List<UserDto> userDtos = new ArrayList<>();
        for (Long id : ids) {
            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                userDtos.add(userMapper.toUserDto(user));
                userRepository.delete(user);
            } else {
                throw new MyCustomException("Có lỗi xảy ra trong quá trình xóa danh sách người dùng!");
            }
        }
        return userDtos;
    }

    private Role buildRole(String roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new MyCustomException("Vai trò không tồn tại: " + roleId));
    }
}
