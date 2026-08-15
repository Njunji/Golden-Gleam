package com.zingo.integrations.mpesaintegration.repository;

import com.zingo.integrations.mpesaintegration.entity.MpesaExpress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MpesaExpressRepository extends JpaRepository<MpesaExpress, UUID> {
    Optional<MpesaExpress> findByCheckoutRequestIdAndMerchantRequestId(String checkoutRequestId, String erchantRequestId);
}
