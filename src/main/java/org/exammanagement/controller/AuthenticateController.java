package org.exammanagement.controller;

import org.exammanagement.config.JwtConfig;
import org.exammanagement.dto.UserDto;
import org.exammanagement.request.*;
import org.exammanagement.response.BaseItemResponse;
import org.exammanagement.response.BaseResponse;
import org.exammanagement.service.AuthenticateService;
import org.exammanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticateController {

    private final AuthenticateService authenticateService;
    private final UserService userService;
    private final JwtConfig jwtConfig;

    // Đăng nhập
    @PostMapping("/login")
    public ResponseEntity<BaseItemResponse<?>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.login(request)));
    }

    // Đăng ký
    @PostMapping("/register")
    public ResponseEntity<BaseItemResponse<?>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.register(request)));
    }

    // Xác thực tài khoản
    @PutMapping("/verify-account")
    public ResponseEntity<BaseItemResponse<?>> verifyAccount(@Valid @RequestBody VerifyAccountRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.verifyAccount(request)));
    }

    // Gửi lại OTP
    @PutMapping("/regenerate-otp")
    public ResponseEntity<BaseItemResponse<?>> regenerateOTP(@Valid @RequestBody RegenerateOtpRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.regenerateOTP(request)));
    }

    // Quên mật khẩu
    @PutMapping("/forgot-password")
    public ResponseEntity<BaseItemResponse<?>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.forgotPassword(request)));
    }

    // Cập nhật thông tin người dùng
    @PutMapping("/profile")
    public ResponseEntity<BaseItemResponse<?>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(BaseResponse.successData(authenticateService.updateProfile(request)));
    }

    // Lấy thông tin người dùng
    @GetMapping("/profile")
    public ResponseEntity<BaseItemResponse<UserDto>> getProfile(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7); // Bỏ "Bearer "
        String email = jwtConfig.getUserIdFromJWT(jwt);
        UserDto userDto = userService.selectUserByEmail(email);
        return ResponseEntity.ok(BaseResponse.successData(userDto));
    }
}
