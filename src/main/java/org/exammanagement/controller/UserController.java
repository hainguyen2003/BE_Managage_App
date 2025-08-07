package org.exammanagement.controller;

import org.exammanagement.dto.UserDto;
import org.exammanagement.request.CreateUserRequest;
import org.exammanagement.request.GetUserRequest;
import org.exammanagement.request.UpdateUserRequest;
import org.exammanagement.response.BaseItemResponse;
import org.exammanagement.response.BaseListResponse;
import org.exammanagement.response.BaseResponse;
import org.exammanagement.mapper.UserMapper;
import org.exammanagement.model.User;
import org.exammanagement.service.UserService;
import io.swagger.annotations.ApiOperation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @ApiOperation(value = "Lấy thông tin nhiều tài khoản")
    @GetMapping("")
    @PreAuthorize("hasAnyAuthority('ADMIN' , 'EMPLOYEE')")
    public ResponseEntity<BaseListResponse<UserDto>> getAllUser(@Valid @ModelAttribute GetUserRequest request) {
        Page<User> page = userService.getAllUser(request, PageRequest.of(request.getStart(), request.getLimit()));
        List<UserDto> userDtos = page.getContent().stream().map(userMapper::toUserDto).collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.successList(userDtos, (int) page.getTotalElements()));
    }

    @ApiOperation(value = "Lấy avatar của một tài khoản")
    @GetMapping("/{id}/avatar")
    public ResponseEntity<Map<String, Object>> getAvatar(@PathVariable("id") Long id) {
        String avatarBase64 = userService.selectUserById(id).getB64();
        return ResponseEntity.ok(Map.of("data", avatarBase64));
    }

    @ApiOperation(value = "Lấy thông tin của một tài khoản")
    @GetMapping("/{id}")
    public ResponseEntity<BaseItemResponse<UserDto>> getUser(@PathVariable("id") Long id) {
        UserDto userDto = userService.selectUserById(id);
        return ResponseEntity.ok(BaseResponse.successData(userDto));
    }

    @ApiOperation(value = "Tạo một người dùng")
    @PostMapping("")
    @PreAuthorize("hasAnyAuthority('ADMIN' , 'EMPLOYEE')")
    public ResponseEntity<BaseItemResponse<UserDto>> createUser(@RequestBody CreateUserRequest request) {
        UserDto userDto = userService.createUser(request);
        return ResponseEntity.ok(BaseResponse.successData(userDto));
    }

    @ApiOperation(value = "Cập nhật một người dùng")
    @PutMapping("")
    public ResponseEntity<BaseItemResponse<UserDto>> updateUser(@RequestBody UpdateUserRequest request) {
        UserDto updatedUser = userService.updateUser(request);
        return ResponseEntity.ok(BaseResponse.successData(updatedUser));
    }

    @ApiOperation(value = "Xóa một người dùng")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<BaseResponse> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(BaseResponse.successMessage("Xóa người dùng thành công"));
    }

    @ApiOperation(value = "Xóa nhiều người dùng")
    @DeleteMapping("/all")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public ResponseEntity<BaseListResponse<UserDto>> deleteAllById(@RequestBody List<Long> ids) {
        List<UserDto> deletedUsers = userService.deleteAllIdUsers(ids);
        return ResponseEntity.ok(BaseResponse.successList(deletedUsers, deletedUsers.size()));
    }

    @ApiOperation(value = "Upload avatar một tài khoản")
    @PostMapping("/{id}/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(@PathVariable("id") Long id,
                                                            @RequestParam("avatar") MultipartFile file) throws IOException {
        UserDto userDto = userService.selectUserById(id);
        userService.changeAvatar(userDto.getEmail(), file.getBytes());
        return getAvatar(id); // Trả về luôn avatar vừa cập nhật
    }
}
