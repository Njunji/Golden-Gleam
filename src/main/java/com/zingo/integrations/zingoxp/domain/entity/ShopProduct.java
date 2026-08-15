package com.zingo.integrations.zingoxp.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shop_product")
public class ShopProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true)
    private UUID publicId;

    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "category")
    private String category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "in_stock", nullable = false)
    private boolean inStock = true;

    @Column(name = "stock_quantity")
    private int stockQuantity;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();

    protected ShopProduct() {}

    public ShopProduct(UUID shopId, String name, String description,
                       BigDecimal price, String category, String brand,
                       int stockQuantity) {
        this.publicId      = UUID.randomUUID();
        this.shopId        = shopId;
        this.name          = name;
        this.description   = description;
        this.price         = price;
        this.category      = category;
        this.brand         = brand;
        this.stockQuantity = stockQuantity;
        this.inStock       = stockQuantity > 0;
    }

    public void updateImage(String imageUrl) {
        this.imageUrl  = imageUrl;
        this.updatedAt = Instant.now();
    }

    public void update(String name, String description, BigDecimal price,
                       String category, String brand, int stockQuantity,
                       boolean inStock, boolean isActive) {
        this.name          = name;
        this.description   = description;
        this.price         = price;
        this.category      = category;
        this.brand         = brand;
        this.stockQuantity = stockQuantity;
        this.inStock       = inStock;
        this.isActive      = isActive;
        this.updatedAt     = Instant.now();
    }

    // Getters
    public Long getId()            { return id; }
    public UUID getPublicId()      { return publicId; }
    public UUID getShopId()        { return shopId; }
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice()   { return price; }
    public String getCategory()    { return category; }
    public String getBrand()       { return brand; }
    public String getImageUrl()    { return imageUrl; }
    public boolean isInStock()     { return inStock; }
    public int getStockQuantity()  { return stockQuantity; }
    public boolean isActive()      { return isActive; }
}