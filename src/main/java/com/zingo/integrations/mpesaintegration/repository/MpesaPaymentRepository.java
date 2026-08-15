package com.zingo.integrations.mpesaintegration.repository;

import com.zingo.integrations.mpesaintegration.entity.MpesaPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MpesaPaymentRepository extends JpaRepository<MpesaPayment,String> {
}