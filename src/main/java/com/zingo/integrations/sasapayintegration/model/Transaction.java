package com.zingo.integrations.sasapayintegration.model;

import com.zingo.integrations.sasapayintegration.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;
import java.security.SecureRandom;
import java.util.Random;

@Data
@Entity
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String transactionId;
    private String merchantReference;
    private String senderAccountNumber;
    private String accountNumber;
    private String sasaCode;
    private String serviceCode;
    private String reason;
    private Double amount;
    private String units;
    private String contactNumber;
    private String pin;
    private String networkCode;
    private Timestamp transactionStartDateAndTime;
    private Timestamp callbackReceivedDateAndTime;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private static final Random RANDOM = new SecureRandom();

    public Transaction() {
        this.transactionId = generateTransactionId();
        this.transactionStartDateAndTime = new Timestamp(System.currentTimeMillis());
    }


    private String generateTransactionId() {
        String prefix = "ZN";
        int randomPartLength = 10;
        String alphanumeric = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder transactionId = new StringBuilder(prefix);

        for (int i = 0; i < randomPartLength; i++) {
            int index = RANDOM.nextInt(alphanumeric.length());
            transactionId.append(alphanumeric.charAt(index));
        }
        return transactionId.toString();
    }

}
