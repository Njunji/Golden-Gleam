package com.zingo.integrations.sasapayintegration.service;

import com.zingo.integrations.sasapayintegration.enums.TransactionStatus;
import com.zingo.integrations.sasapayintegration.model.Callback;
import com.zingo.integrations.sasapayintegration.model.Transaction;
import com.zingo.integrations.sasapayintegration.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CallbackService {

    private final TransactionRepository transactionRepository;

    public Transaction processCallback(Callback callback) {
        log.info("CallBack response from sasaPay {}", callback.toString());
        Transaction transaction = transactionRepository.findByMerchantReference(callback.getMerchantReference());

        if (transaction == null) {
            transaction = new Transaction();
            transaction.setMerchantReference(callback.getMerchantReference());
            transaction.setStatus(TransactionStatus.PENDING);
            log.info("New transaction created with Merchant Reference: {}", callback.getMerchantReference());

            if ("0".equals(callback.getResultCode())) {
                log.info("Transaction status is updated to SUCCESS");
                transaction.setStatus(TransactionStatus.SUCCESS);
            }
        } else {
            if ("0".equals(callback.getResultCode())) {
                log.info("Transaction status updated to SUCCESS");
                transaction.setStatus(TransactionStatus.SUCCESS);
            } else {
                log.info("Transaction status updated to FAILED");
                transaction.setStatus(TransactionStatus.FAILED);
            }
        }
       /* if (transaction == null) {
            transaction = new Transaction();
            transaction.setMerchantReference(callback.getMerchantReference());
            transaction.setStatus(TransactionStatus.PENDING);
            log.info("New transaction created with Merchant Reference: {}", callback.getMerchantReference());

            if (callback.getResultCode() != null && callback.getResultCode().equals("0")) {
                log.info("Transaction status is updated to SUCCESS");
                transaction.setMerchantReference(callback.getMerchantReference());
                transaction.setStatus(TransactionStatus.SUCCESS);
            }

        } else {
            if (callback.getResultCode() != null && callback.getResultCode().equals("0")) {
                log.info("Transaction status updated to SUCCESS");
                transaction.setStatus(TransactionStatus.SUCCESS);
            } else {
                log.info("Transaction status updated to FAILED");
                transaction.setStatus(TransactionStatus.FAILED);
            }
        }*/
        transaction.setSenderAccountNumber(callback.getSenderAccountNumber());
        transaction.setAccountNumber(callback.getAccountNumber());
        transaction.setMerchantReference(callback.getMerchantReference());
        transaction.setServiceCode(callback.getServiceCode());
        transaction.setNetworkCode(callback.getNetworkCode());
        transaction.setReason(callback.getResultDesc());
        transaction.setSasaCode(callback.getTransactionCode());
        transaction.setAmount(callback.getAmount());
        transaction.setPin(callback.getPin());
        transaction.setUnits(callback.getUnits());
        transaction.setContactNumber(callback.getContactNumber());
        transaction.setCallbackReceivedDateAndTime(callback.getTransTime());


        return transactionRepository.save(transaction);
    }
}