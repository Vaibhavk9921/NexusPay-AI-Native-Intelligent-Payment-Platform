package com.nexuspay.account.web.dto;

import java.time.Instant;
import java.util.UUID;

import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.domain.KycStatus;

public record CustomerResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        KycStatus kycStatus,
        Instant createdAt) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getKycStatus(),
                customer.getCreatedAt());
    }
}