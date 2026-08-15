package com.zingo.integrations.zingoecommerce.order.domain.user.repository;

import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserAddressToUpdate;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserEmail;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPhoneNumber;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPublicId;

import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> get(UserPublicId userPublicId);

    Optional<User> getOneByEmail(UserEmail userEmail);

    void updateAddress(UserPublicId userPublicId, UserAddressToUpdate userAddress);

    Optional<User> getOneByPhone(UserPhoneNumber phoneNumber);
}