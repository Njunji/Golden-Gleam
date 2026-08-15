package com.zingo.integrations.zingoxp.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shop_profile")
public class ShopProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true)
    private UUID publicId;

    @Column(name = "owner_public_id", nullable = false, unique = true)
    private UUID ownerPublicId;

    @Column(name = "shop_name", nullable = false)
    private String shopName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "latitude", nullable = false)
    private double latitude;

    @Column(name = "longitude", nullable = false)
    private double longitude;

    @Column(name = "address")
    private String address;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();

    protected ShopProfile() {}

    public ShopProfile(UUID ownerPublicId, String shopName, String description,
                       String phoneNumber, String email, double latitude,
                       double longitude, String address, String city, String country) {
        this.publicId      = UUID.randomUUID();
        this.ownerPublicId = ownerPublicId;
        this.shopName      = shopName;
        this.description   = description;
        this.phoneNumber   = phoneNumber;
        this.email         = email;
        this.latitude      = latitude;
        this.longitude     = longitude;
        this.address       = address;
        this.city          = city;
        this.country       = country;
    }

    public void updateLocation(double lat, double lng, String address) {
        this.latitude  = lat;
        this.longitude = lng;
        this.address   = address;
        this.updatedAt = Instant.now();
    }

    public void updateImage(String imageUrl) {
        this.imageUrl  = imageUrl;
        this.updatedAt = Instant.now();
    }

    public void updateDetails(String shopName, String description, String phoneNumber,
                              String email, String address, String city, String country) {
        this.shopName    = shopName;
        this.description = description;
        this.phoneNumber = phoneNumber;
        this.email       = email;
        this.address     = address;
        this.city        = city;
        this.country     = country;
        this.updatedAt   = Instant.now();
    }

    public void deactivate() { this.isActive = false; this.updatedAt = Instant.now(); }
    public void activate()   { this.isActive = true;  this.updatedAt = Instant.now(); }

    // Getters
    public Long getId()            { return id; }
    public UUID getPublicId()      { return publicId; }
    public UUID getOwnerPublicId() { return ownerPublicId; }
    public String getShopName()    { return shopName; }
    public String getDescription() { return description; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail()       { return email; }
    public String getImageUrl()    { return imageUrl; }
    public double getLatitude()    { return latitude; }
    public double getLongitude()   { return longitude; }
    public String getAddress()     { return address; }
    public String getCity()        { return city; }
    public String getCountry()     { return country; }
    public boolean isActive()      { return isActive; }
}
