package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity;

import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.UserBuilder;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "ecommerce_user")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_gen")
    @SequenceGenerator(name = "user_gen", sequenceName = "user_sequence", allocationSize = 1)
    private Long id;

    @Column(name = "public_id", unique = true, nullable = false)
    private UUID publicId;

    @Column(name = "phone_number", unique = true, nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "first_name", nullable = false)
    private String firstname;

    @Column(name = "last_name", nullable = false)
    private String lastname;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "address_street")
    private String addressStreet;

    @Column(name = "address_city")
    private String addressCity;

    @Column(name = "address_country")
    private String addressCountry;

    @Column(name = "address_zip_code")
    private String addressZipCode;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;

    @Column(name = "last_seen")
    private Instant lastSeen;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified = false;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_authority",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "authority_name")
    )
    private Set<AuthorityEntity> authorities;

    protected UserEntity() {}

    // ====================== Mapping Methods ======================

    public static UserEntity from(User user) {
        UserEntity entity = new UserEntity();
        entity.id = user.getDbId();
        entity.publicId = user.getUserPublicId() != null ? user.getUserPublicId().value() : null;
        entity.phoneNumber = user.getPhoneNumber().value();
        entity.firstname = user.getFirstname().value();
        entity.lastname = user.getLastname().value();
        entity.email = user.getEmail() != null ? user.getEmail().value() : null;
        entity.password = user.getPassword();
        entity.imageUrl = user.getImageUrl() != null ? user.getImageUrl().value() : null;
        entity.createdDate = user.getCreatedDate();
        entity.lastModifiedDate = user.getLastModifiedDate();
        entity.lastSeen = user.getLastSeen();
        entity.phoneVerified = user.isPhoneVerified();

        // Address mapping - Correct for Record
        if (user.getUserAddress() != null) {
            UserAddress addr = user.getUserAddress();
            entity.addressStreet = addr.street();
            entity.addressCity = addr.city();
            entity.addressCountry = addr.country();
            entity.addressZipCode = addr.zipCode();
        }

        entity.authorities = AuthorityEntity.from(user.getAuthorities());

        return entity;
    }

    public void updateFromUser(User user) {
        this.firstname = user.getFirstname().value();
        this.lastname = user.getLastname().value();
        this.email = user.getEmail() != null ? user.getEmail().value() : null;
        this.imageUrl = user.getImageUrl() != null ? user.getImageUrl().value() : null;
        this.phoneVerified = user.isPhoneVerified();
        this.lastModifiedDate = Instant.now();

        if (user.getUserAddress() != null) {
            UserAddress addr = user.getUserAddress();
            this.addressStreet = addr.street();
            this.addressCity = addr.city();
            this.addressCountry = addr.country();
            this.addressZipCode = addr.zipCode();
        }

        if (user.getAuthorities() != null) {
            this.authorities = AuthorityEntity.from(user.getAuthorities());
        }
    }

    public User toDomain() {
        UserAddress userAddress = null;
        if (addressStreet != null || addressCity != null || addressCountry != null || addressZipCode != null) {
            userAddress = new UserAddress(
                    addressStreet,
                    addressCity,
                    addressZipCode,
                    addressCountry
            );
        }

        return UserBuilder.user()
                .dbId(this.id)
                .userPublicId(this.publicId != null ? new UserPublicId(this.publicId) : null)
                .phoneNumber(new UserPhoneNumber(this.phoneNumber))
                .firstname(new UserFirstname(this.firstname))
                .lastname(new UserLastname(this.lastname))
                .email(this.email != null ? new UserEmail(this.email) : null)
                .password(this.password)
                .imageUrl(this.imageUrl != null ? new UserImageUrl(this.imageUrl) : null)
                .userAddress(userAddress)
                .createdDate(this.createdDate)
                .lastModifiedDate(this.lastModifiedDate)
                .lastSeen(this.lastSeen)
                .phoneVerified(this.phoneVerified)
                .authorities(AuthorityEntity.toDomain(this.authorities))
                .build();
    }

    // Getters
    public Long getId() { return id; }
    public UUID getPublicId() { return publicId; }
    public String getAddressStreet() { return addressStreet; }
    public String getAddressCity() { return addressCity; }
    public String getAddressCountry() { return addressCountry; }
    public String getAddressZipCode() { return addressZipCode; }
}