package com.zingo.integrations.zingoecommerce.order.domain.user.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.AuthDtos;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import com.zingo.integrations.zingoecommerce.order.domain.user.repository.UserRepository;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPhoneNumber;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserLoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    public UserLoginService(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public ApiResponse<AuthDtos.AuthResponse> login(String phoneNumberStr,
                                                    String pin, boolean rememberMe) {
        if (pin == null || !pin.matches("\\d{4}")) {
            return ApiResponse.error("PIN must be exactly 4 digits");
        }

        UserPhoneNumber phoneNumber = new UserPhoneNumber(phoneNumberStr);
        Optional<User> found = userRepository.getOneByPhone(phoneNumber);

        if (found.isEmpty()) {
            return ApiResponse.error("Invalid credentials");
        }

        User user = found.get();

        if (user.getPassword() == null) {
            return ApiResponse.error("PIN not set. Please complete registration first.");
        }

        if (!passwordEncoder.matches(pin, user.getPassword())) {
            return ApiResponse.error("Invalid credentials");
        }

        return ApiResponse.ok("Login successful", tokenProvider.generateTokens(user, rememberMe));
    }
}
