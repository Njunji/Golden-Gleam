package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.repository;

import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import com.zingo.integrations.zingoecommerce.order.domain.user.repository.UserRepository;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserAddressToUpdate;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserEmail;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPhoneNumber;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPublicId;
import com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity.UserEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
public class SpringDataUserRepository implements UserRepository {

    private final JpaUserRepository jpaUserRepository;

    public SpringDataUserRepository(JpaUserRepository jpaUserRepository) {
        this.jpaUserRepository = jpaUserRepository;
    }

    @Override
    public void save(User user) {
        if (user.getDbId() != null) {
            Optional<UserEntity> existingOpt = jpaUserRepository.findById(user.getDbId());
            if (existingOpt.isPresent()) {
                UserEntity existing = existingOpt.get();
                existing.updateFromUser(user);           // Update existing entity
                jpaUserRepository.saveAndFlush(existing);
            } else {
                // Fallback: treat as new if ID not found
                jpaUserRepository.save(UserEntity.from(user));
            }
        } else {
            jpaUserRepository.save(UserEntity.from(user));
        }
    }

    @Override
    public Optional<User> get(UserPublicId userPublicId) {
        return jpaUserRepository.findOneByPublicId(userPublicId.value())
                .map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> getOneByEmail(UserEmail userEmail) {
        return jpaUserRepository.findByEmail(userEmail.value())
                .map(UserEntity::toDomain);
    }

    @Override
    public void updateAddress(UserPublicId userPublicId, UserAddressToUpdate userAddress) {
        jpaUserRepository.updateAddress(userPublicId.value(),
                userAddress.userAddress().street(),
                userAddress.userAddress().city(),
                userAddress.userAddress().country(),
                userAddress.userAddress().zipCode());
    }

    @Override
    public Optional<User> getOneByPhone(UserPhoneNumber phoneNumber) {
        return jpaUserRepository.findByPhoneNumber(phoneNumber.value())
                .map(UserEntity::toDomain);
    }

}
