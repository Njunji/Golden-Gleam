package com.zingo.integrations.zingoecommerce.order.domain.user.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.AuthDtos;
import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.RegistrationSession;
import com.zingo.integrations.zingoecommerce.order.domain.order.repository.RegistrationSessionRepository;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.Authority;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.UserBuilder;
import com.zingo.integrations.zingoecommerce.order.domain.user.repository.UserRepository;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final RegistrationSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final TokenProvider tokenProvider;

    public UserRegistrationService(UserRepository userRepository,
                                   RegistrationSessionRepository sessionRepository,
                                   PasswordEncoder passwordEncoder,
                                   EmailService emailService,
                                   TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.tokenProvider = tokenProvider;
    }

    // ==================== STEP 1: INITIATE ====================

    public ApiResponse<AuthDtos.RegisterInitiateResponse> initiateRegistration(
            String phoneNumberStr, String firstname, String lastname, String email) {

        if (email == null || email.isBlank()) {
            return ApiResponse.error("Email is required");
        }

        UserPhoneNumber phoneNumber = new UserPhoneNumber(phoneNumberStr);

        if (userRepository.getOneByPhone(phoneNumber).isPresent()) {
            return ApiResponse.error("Phone number already registered");
        }

        if (userRepository.getOneByEmail(new UserEmail(email)).isPresent()) {
            return ApiResponse.error("Email already registered");
        }

        // If a session exists for this phone, check if it's still active
        Optional<RegistrationSession> existingSession = sessionRepository.findByPhoneNumber(phoneNumberStr);

        if (existingSession.isPresent()) {
            RegistrationSession existing = existingSession.get();
            if (!existing.isSessionExpired()) {
                return ApiResponse.error(
                        "A registration is already in progress for this number. " +
                                "Please check your email for the OTP or try again later."
                );
            }
            // Expired — safe to delete and start fresh
            sessionRepository.delete(existing);
            sessionRepository.flush();
        }

        String otpCode           = generateOtpCode();
        String registrationToken = UUID.randomUUID().toString();
        Instant otpExpiresAt     = Instant.now().plus(10, ChronoUnit.MINUTES);
        Instant sessionExpiresAt = Instant.now().plus(15, ChronoUnit.MINUTES);

        RegistrationSession session = new RegistrationSession(
                registrationToken, phoneNumberStr,
                firstname, lastname, email,
                otpCode, otpExpiresAt, sessionExpiresAt, "ROLE_USER"
        );

        sessionRepository.save(session);

        try {
            emailService.sendOtpResend(email, firstname, otpCode); // Use sendOtpResend when deploying to Render
        } catch (Exception e) {
            log.error("Failed to send OTP email during registration for phone: {} — reason: {}", phoneNumberStr, e.getMessage(), e);
            sessionRepository.delete(session);
            return ApiResponse.error("Failed to send OTP email. Please try again.");
        }

        String maskedEmail = maskEmail(email);

        return ApiResponse.ok(
                "OTP sent to " + maskedEmail,
                new AuthDtos.RegisterInitiateResponse(registrationToken, maskedEmail)
        );
    }

    public ApiResponse<AuthDtos.RegisterInitiateResponse> initiateShopOwnerRegistration(
            String phoneNumberStr, String firstname, String lastname,
            String email, String shopName) {

        if (email == null || email.isBlank()) {
            return ApiResponse.error("Email is required");
        }

        UserPhoneNumber phoneNumber = new UserPhoneNumber(phoneNumberStr);

        if (userRepository.getOneByPhone(phoneNumber).isPresent()) {
            return ApiResponse.error("Phone number already registered");
        }

        if (userRepository.getOneByEmail(new UserEmail(email)).isPresent()) {
            return ApiResponse.error("Email already registered");
        }

        Optional<RegistrationSession> existingSession = sessionRepository
                .findByPhoneNumber(phoneNumberStr);

        if (existingSession.isPresent()) {
            RegistrationSession existing = existingSession.get();
            if (!existing.isSessionExpired()) {
                return ApiResponse.error(
                        "A registration is already in progress for this number. " +
                                "Please check your email for the OTP or try again later."
                );
            }
            sessionRepository.delete(existing);
            sessionRepository.flush();
        }

        String otpCode           = generateOtpCode();
        String registrationToken = UUID.randomUUID().toString();
        Instant otpExpiresAt     = Instant.now().plus(5, ChronoUnit.MINUTES);
        Instant sessionExpiresAt = Instant.now().plus(10, ChronoUnit.MINUTES);

        RegistrationSession session = new RegistrationSession(
                registrationToken, phoneNumberStr,
                firstname, lastname, email,
                otpCode, otpExpiresAt, sessionExpiresAt, "ROLE_SHOPOWNER"
        );

        sessionRepository.save(session);

        try {
            emailService.sendOtpResend(email, firstname, otpCode); // Use sendOtpResend when deploying to Render
        } catch (Exception e) {
            log.error("Failed to send OTP email: {}", e.getMessage(), e);
            sessionRepository.delete(session);
            return ApiResponse.error("Failed to send OTP email. Please try again.");
        }

        String maskedEmail = maskEmail(email);

        return ApiResponse.ok(
                "OTP sent to " + maskedEmail,
                new AuthDtos.RegisterInitiateResponse(registrationToken, maskedEmail)
        );
    }

    // ==================== STEP 2: VERIFY OTP ====================

    public ApiResponse<Void> verifyOtp(String registrationToken, String otpCode) {
        ApiResponse<RegistrationSession> sessionResult = getValidSession(registrationToken);

        if (!sessionResult.success()) {
            return ApiResponse.error(sessionResult.message());
        }

        RegistrationSession session = sessionResult.data();

        if (session.isOtpVerified() || !session.isOtpValid(otpCode)) {
            return ApiResponse.error(
                    session.isOtpVerified()
                            ? "OTP has already been verified. Please proceed to set your PIN."
                            : "Invalid or expired OTP"
            );
        }

        session.markOtpVerified();
        session.extendSession(10);
        sessionRepository.save(session);

        return ApiResponse.ok("OTP verified successfully");
    }

    // ==================== STEP 3: SET PIN ====================

    public ApiResponse<AuthDtos.AuthResponse> setPin(String registrationToken,
                                                     String pin, String confirmPin,
                                                     boolean rememberMe) {
        if (pin == null || !pin.matches("\\d{4}")) {
            return ApiResponse.error("PIN must be exactly 4 digits");
        }

        if (!pin.equals(confirmPin)) {
            return ApiResponse.error("PINs do not match");
        }

        ApiResponse<RegistrationSession> sessionResult = getValidSession(registrationToken);

        if (!sessionResult.success()) {
            return ApiResponse.error(sessionResult.message());
        }

        RegistrationSession session = sessionResult.data();

        if (!session.isOtpVerified()) {
            return ApiResponse.error("OTP has not been verified yet");
        }

        UserPhoneNumber phoneNumber = new UserPhoneNumber(session.getPhoneNumber());

        String roleName = session.getRole() != null ? session.getRole() : "ROLE_USER";

        User user = UserBuilder.user()
                .phoneNumber(phoneNumber)
                .firstname(new UserFirstname(session.getFirstname()))
                .lastname(new UserLastname(session.getLastname()))
                .email(new UserEmail(session.getEmail()))
                .password(passwordEncoder.encode(pin))
                .phoneVerified(true)
                .lastSeen(Instant.now())
                .authorities(Set.of(new Authority(new AuthorityName("ROLE_USER"))))
                .authorities(Set.of(new Authority(new AuthorityName(roleName))))
                .build();

        user.initFieldForSignup();
        userRepository.save(user);

        session.markUsed();
        sessionRepository.delete(session);

        AuthDtos.AuthResponse tokens = tokenProvider.generateTokens(user, rememberMe);

        return ApiResponse.ok("Registration complete", tokens);
    }

    // ==================== HELPERS ====================

    private ApiResponse<RegistrationSession> getValidSession(String registrationToken) {
        Optional<RegistrationSession> found = sessionRepository
                .findByRegistrationToken(registrationToken);

        if (found.isEmpty()) {
            return ApiResponse.error("Registration session not found or expired");
        }

        RegistrationSession session = found.get();

        if (session.isSessionExpired()) {
            sessionRepository.delete(session);
            return ApiResponse.error("Registration session not found or expired");
        }

        if (session.isUsed()) {
            return ApiResponse.error("Registration session has already been used");
        }

        return ApiResponse.ok("Session valid", session);
    }

    private String generateOtpCode() {
        return String.format("%06d", (int) (Math.random() * 900000));
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        return local.substring(0, Math.min(2, local.length())) + "**" + domain;
    }
}