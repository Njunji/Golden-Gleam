package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.repository;

import com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmail(String email);

    List<UserEntity> findByPublicIdIn(List<UUID> publicIds);

    Optional<UserEntity> findOneByPublicId(UUID publicId);

    Optional<UserEntity> findByPhoneNumber(String phoneNumber);

    @Modifying
    @Query("""
            UPDATE UserEntity u
            SET u.addressStreet = :street,
                u.addressCity = :city,
                u.addressCountry = :country,
                u.addressZipCode = :zipCode
            WHERE u.publicId = :userPublicId
            """)
    void updateAddress(@Param("userPublicId") UUID userPublicId,
                       @Param("street") String street,
                       @Param("city") String city,
                       @Param("country") String country,
                       @Param("zipCode") String zipCode);
}