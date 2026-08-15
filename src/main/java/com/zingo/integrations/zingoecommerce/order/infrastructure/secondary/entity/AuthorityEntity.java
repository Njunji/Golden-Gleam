package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity;

import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.Authority;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.AuthorityName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "authority")
public class AuthorityEntity implements Serializable {

    @NotNull
    @Size(max = 50)
    @Id
    @Column(length = 50)
    private String name;

    protected AuthorityEntity() {
    }

    public AuthorityEntity(String name) {
        this.name = name;
    }

    // ====================== Mapping Methods ======================

    public static Set<AuthorityEntity> from(Set<Authority> authorities) {
        if (authorities == null) return Set.of();

        return authorities.stream()
                .map(authority -> new AuthorityEntity(authority.getName().name()))
                .collect(Collectors.toSet());
    }

    public static Set<Authority> toDomain(Set<AuthorityEntity> authorityEntities) {
        if (authorityEntities == null) return Set.of();

        return authorityEntities.stream()
                .map(entity -> new Authority(new AuthorityName(entity.getName())))
                .collect(Collectors.toSet());
    }

    // ====================== Getters & Setters ======================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // ====================== Equals & HashCode ======================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthorityEntity that)) return false;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}