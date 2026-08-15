package com.zingo.integrations.zingoxp.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "xp_config")
public class XPConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true)
    private String key;

    @Column(name = "config_value", nullable = false)
    private String value;

    @Column(name = "description")
    private String description;

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();

    protected XPConfig() {}

    public void updateValue(String value) {
        this.value = value;
        this.updatedAt = Instant.now();
    }

    public Long getId()          { return id; }
    public String getKey()       { return key; }
    public String getValue()     { return value; }
    public String getDescription() { return description; }
}
