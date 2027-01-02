package com.nexuspay.account.web.dto;

import java.time.Instant;
import java.util.UUID;

import com.nexuspay.account.domain.Account;
import com.nexuspay.account.domain.AccountStatus;

public record AccountResponse(
        UUID id,
        UUID customerId,
        String accountNumber,
        String paymentAddress,
        String currency,
        AccountStatus status,
        Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getPaymentAddress(),
                account.getCurrency(),
                account.getStatus(),
                account.getCreatedAt());
    }
}