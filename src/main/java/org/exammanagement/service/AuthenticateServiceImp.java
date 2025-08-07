package org.exammanagement.service;

import lombok.RequiredArgsConstructor;
import org.exammanagement.config.JwtConfig;
import org.exammanagement.custom.CustomUserDetails;
import org.exammanagement.dto.UserDto;
import org.exammanagement.exception.AuthenticateException;
import org.exammanagement.exception.DataExistException;
import org.exammanagement.exception.DataNotFoundException;
import org.exammanagement.exception.MyCustomException;
import org.exammanagement.mapper.UserMapper;
import org.exammanagement.model.Role;
import org.exammanagement.model.User;
import org.exammanagement.repository.RoleRepository;
import org.exammanagement.repository.UserRepository;
import org.exammanagement.request.*;
import org.exammanagement.response.LoginResponse;
import org.exammanagement.response.RegisterResponse;
import org.exammanagement.util.MailUtil;
import org.exammanagement.util.OtpUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticateServiceImp implements AuthenticateService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;
    private final AuthenticationManager authenticationManager;
    private final MailUtil mailUtil;
    private final UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (!userOptional.isPresent()) {
            throw new AuthenticateException("Email hoặc mật khẩu không chính xác");
        }
        User user = userOptional.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticateException("Email hoặc mật khẩu không chính xác");
        }
        if (user.getBlock()) {
            throw new AuthenticateException("Tài khoản chưa được xác thực");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return LoginResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .token(jwtConfig.generateToken(user))
                .roles(roles)
                .build();
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isPresent()) {
            throw new DataExistException("Email đã tồn tại");
        }

        // ✅ Gán role mặc định là "EMPLOYEE"
        Role defaultRole = roleRepository.findById("EMPLOYEE")
                .orElseThrow(() -> new DataNotFoundException("Không tìm thấy vai trò nhân viên"));

        // ✅ Tạo OTP gửi mail
        String otp = OtpUtil.generateOtp();

        User user = new User();
        user.setAddress(request.getAddress());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setIsSuperAdmin(false);
        user.setBlock(true); // chưa xác thực
        user.setPhone(request.getPhone());
        user.setBalance(0);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setOtp(otp);
        user.setOtpGeneratedTime(Instant.now());
        user.setRole(defaultRole); // ✅ bắt buộc có role

        // Gửi mail chứa OTP
        mailUtil.sendOtpEmail(user.getEmail(), otp);

        // Lưu người dùng vào DB
        userRepository.saveAndFlush(user);

        return RegisterResponse.builder()
                .email(user.getEmail())
                .fullName(user.getFullName())
                .address(user.getAddress())
                .phone(user.getPhone())
                .build();
    }

    @Override
    public String verifyAccount(VerifyAccountRequest request) {
        String email = request.getEmail();
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            throw new DataNotFoundException("Không tồn tại người dùng có email là: " + email);
        }
        User user = userOptional.get();
            if (user.getOtp().equals(request.getOtp()) &&
                Duration.between(user.getOtpGeneratedTime(), Instant.now()).getSeconds() < (2 * 60)) {
            user.setBlock(false);
            userRepository.save(user);
            return "OTP đã xác thực thành công.";
        } else {
            throw new MyCustomException("Hãy tạo lại OTP và thử lại.");
        }
    }

    @Override
    public String regenerateOTP(RegenerateOtpRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (!userOptional.isPresent()) {
            throw new DataNotFoundException("Không tồn tại người dùng có email là: " + request.getEmail());
        }
        String otp = OtpUtil.generateOtp();
        User user = userOptional.get();
        user.setOtp(otp);
        user.setOtpGeneratedTime(Instant.now());
        userRepository.save(user);
        mailUtil.sendOtpEmail(request.getEmail(), otp);
        return "Email đã gửi... Hãy xác thực trong 2 phút";
    }

    @Override
    public String forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail();
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            throw new DataNotFoundException("Không tồn tại người dùng có email là: " + email);
        }
        User user = userOptional.get();
        if (user.getOtp().equals(request.getOtp()) &&
                Duration.between(user.getOtpGeneratedTime(), Instant.now()).getSeconds() < (1 * 60)) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(user);
            return "OTP đã xác thực thành công.";
        } else {
            throw new MyCustomException("Hãy tạo lại OTP và thử lại.");
        }
    }

    @Override
    public UserDto updateProfile(UpdateProfileRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (!userOptional.isPresent()) {
            throw new DataExistException("Người dùng không tồn tại");
        }
        try {
            User user = userOptional.get();
            user.setFullName(request.getFullName());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            return userMapper.toUserDto(userRepository.saveAndFlush(user));
        } catch (Exception e) {
            throw new MyCustomException("Có lỗi xảy ra trong quá trình cập nhật người dùng");
        }
    }
}
