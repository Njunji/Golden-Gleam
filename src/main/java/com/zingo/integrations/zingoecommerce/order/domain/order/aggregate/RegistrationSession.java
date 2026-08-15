package com.zingo.integrations.zingoecommerce.order.domain.order.aggregate;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "registration_sessions")
public class RegistrationSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String registrationToken;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    @Column(nullable = false)
    private String firstname;

    @Column(nullable = false)
    private String lastname;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String otpCode;

    @Column(nullable = false)
    private Instant otpExpiresAt;

    @Column(nullable = false)
    private Instant sessionExpiresAt;

    @Column(nullable = false)
    private boolean otpVerified = false;

    @Column(nullable = false)
    private boolean used = false;

    @Column(nullable = false)
    private String role = "ROLE_USER";

    protected RegistrationSession() {}

    public RegistrationSession(String registrationToken, String phoneNumber,
                               String firstname, String lastname,
                               String email, String otpCode,
                               Instant otpExpiresAt, Instant sessionExpiresAt, String role) {
        this.registrationToken = registrationToken;
        this.phoneNumber = phoneNumber;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.otpCode = otpCode;
        this.otpExpiresAt = otpExpiresAt;
        this.sessionExpiresAt = sessionExpiresAt;
        this.role = role != null ? role : "ROLE_USER";
    }

    public boolean isOtpValid(String code) {
        return !used && otpCode.equals(code) && Instant.now().isBefore(otpExpiresAt);
    }

    public boolean isSessionExpired() {
        return Instant.now().isAfter(sessionExpiresAt);
    }

    public void markOtpVerified() {
        this.otpVerified = true;
    }

    public void extendSession(long minutes) {
        this.sessionExpiresAt = Instant.now().plus(minutes, ChronoUnit.MINUTES);
    }

    public void markUsed() {
        this.used = true;
    }

    // === Getters ===

    public Long getId() {
        return id;
    }

    public String getRegistrationToken() {
        return registrationToken;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getEmail() {
        return email;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public Instant getOtpExpiresAt() {
        return otpExpiresAt;
    }

    public Instant getSessionExpiresAt() {
        return sessionExpiresAt;
    }

    public boolean isOtpVerified() {
        return otpVerified;
    }

    public boolean isUsed() {
        return used;
    }

    public String getRole() {
        return role;
    }
}