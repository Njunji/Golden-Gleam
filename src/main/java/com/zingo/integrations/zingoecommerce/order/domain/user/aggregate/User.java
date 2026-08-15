package com.zingo.integrations.zingoecommerce.order.domain.user.aggregate;

import com.zingo.integrations.zingoecommerce.order.domain.user.vo.*;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserLastname;
import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;
import org.jilt.Builder;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Builder
public class User {

    private Long dbId;

    private UserPublicId userPublicId;
    private UserPhoneNumber phoneNumber;

    private UserFirstname firstname;
    private UserLastname lastname;
    private UserEmail email;

    private String password;

    private UserImageUrl imageUrl;
    private UserAddress userAddress;

    private Instant createdDate;
    private Instant lastModifiedDate;
    private Instant lastSeen;

    private Set<Authority> authorities;

    private boolean phoneVerified = false;

    // ==================== Full Constructor for Builder ====================
    public User(Long dbId, UserPublicId userPublicId, UserPhoneNumber phoneNumber,
                UserFirstname firstname, UserLastname lastname, UserEmail email,
                String password, UserImageUrl imageUrl, UserAddress userAddress,
                Instant createdDate, Instant lastModifiedDate, Instant lastSeen,
                Set<Authority> authorities, boolean phoneVerified) {

        this.dbId = dbId;
        this.userPublicId = userPublicId;
        this.phoneNumber = phoneNumber;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.imageUrl = imageUrl;
        this.userAddress = userAddress;
        this.createdDate = createdDate != null ? createdDate : Instant.now();
        this.lastModifiedDate = lastModifiedDate != null ? lastModifiedDate : Instant.now();
        this.lastSeen = lastSeen;
        this.authorities = authorities != null ? Set.copyOf(authorities) : Set.of();
        this.phoneVerified = phoneVerified;

        assertMandatoryFields();
    }

    private void assertMandatoryFields() {
        Assert.notNull("phoneNumber", phoneNumber);
        Assert.notNull("firstname", firstname);
        Assert.notNull("lastname", lastname);
        Assert.notNull("authorities", authorities);
    }

    // ==================== Business Methods ====================

    public void initFieldForSignup() {
        if (this.userPublicId == null) {
            this.userPublicId = new UserPublicId(UUID.randomUUID());
        }
    }

    public void verifyPhone() {
        this.phoneVerified = true;
        this.lastModifiedDate = Instant.now();
    }

    public void updatePassword(String newHashedPassword) {
        this.password = newHashedPassword;
        this.lastModifiedDate = Instant.now();
    }

    public void updateLastSeen() {
        this.lastSeen = Instant.now();
    }

    public void updateFromUser(User other) {
        this.firstname = other.firstname;
        this.lastname = other.lastname;
        this.email = other.email;
        this.imageUrl = other.imageUrl;
        this.lastModifiedDate = Instant.now();
    }

    // ==================== Getters ====================

    public Long getDbId() { return dbId; }
    public UserPublicId getUserPublicId() { return userPublicId; }
    public UserPhoneNumber getPhoneNumber() { return phoneNumber; }
    public UserFirstname getFirstname() { return firstname; }
    public UserLastname getLastname() { return lastname; }
    public UserEmail getEmail() { return email; }
    public String getPassword() { return password; }
    public UserImageUrl getImageUrl() { return imageUrl; }
    public UserAddress getUserAddress() { return userAddress; }
    public Instant getCreatedDate() { return createdDate; }
    public Instant getLastModifiedDate() { return lastModifiedDate; }
    public Instant getLastSeen() { return lastSeen; }
    public Set<Authority> getAuthorities() { return authorities; }
    public boolean isPhoneVerified() { return phoneVerified; }



    public static User fromTokenAttributes(Map<String, Object> attributes, List<String> rolesFromAccessToken) {
        UserBuilder builder = UserBuilder.user();

        if (attributes.containsKey("preferred_email")) {
            builder.email(new UserEmail(attributes.get("preferred_email").toString()));
        }
        if (attributes.containsKey("last_name")) {
            builder.lastname(new UserLastname(attributes.get("last_name").toString()));
        }
        if (attributes.containsKey("first_name")) {
            builder.firstname(new UserFirstname(attributes.get("first_name").toString()));
        }
        if (attributes.containsKey("picture")) {
            builder.imageUrl(new UserImageUrl(attributes.get("picture").toString()));
        }
        if (attributes.containsKey("last_signed_in")) {
            builder.lastSeen(Instant.parse(attributes.get("last_signed_in").toString()));
        }

        Set<Authority> authorities = rolesFromAccessToken.stream()
                .map(role -> new Authority(new AuthorityName(role)))
                .collect(Collectors.toSet());

        builder.authorities(authorities);

        return builder.build();
    }
    // ==================== Business Methods ====================

    public void updateAddress(UserAddress newAddress) {
        this.userAddress = newAddress;
        this.lastModifiedDate = Instant.now();
    }
}