package org.exammanagement.service;


import org.exammanagement.dto.UserDto;
import org.exammanagement.request.*;
import org.exammanagement.response.LoginResponse;
import org.exammanagement.response.RegisterResponse;

public interface AuthenticateService {
    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);
    String verifyAccount(VerifyAccountRequest request);

    String regenerateOTP(RegenerateOtpRequest request);

    String forgotPassword(ForgotPasswordRequest request);

    UserDto updateProfile(UpdateProfileRequest request);
}
