package org.exammanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.exammanagement.constant.Constant;
import org.exammanagement.custom.CustomUserDetails;
import org.exammanagement.model.User;
import org.exammanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailServiceImp implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByEmail(username);
        if (!userOptional.isPresent())
            throw new UsernameNotFoundException(Constant.ErrorMessageAuthValidation.WRONG_USERNAME_OR_PASSWORD);
        User user = userOptional.get();
        return CustomUserDetails.builder()
                .email(user.getEmail())
                .password(user.getPassword())
                .userName(user.getEmail())
                .name(user.getFullName())
                .id(user.getId())
                .authorities(user.getAuthorities())
                .build();
    }
}
