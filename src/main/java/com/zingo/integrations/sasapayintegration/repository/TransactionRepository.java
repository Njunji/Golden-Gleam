package com.zingo.integrations.sasapayintegration.repository;

import com.zingo.integrations.sasapayintegration.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
        Transaction findByMerchantReference(String merchantReference);

}
