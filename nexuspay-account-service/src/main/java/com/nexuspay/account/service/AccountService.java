package com.nexuspay.account.service;

import java.util.Currency;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexuspay.account.domain.Account;
import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.domain.KycStatus;
import com.nexuspay.account.repository.AccountRepository;
import com.nexuspay.common.exception.BusinessRuleException;
import com.nexuspay.common.exception.ConflictException;
import com.nexuspay.common.exception.ResourceNotFoundException;
import com.nexuspay.common.payment.PaymentAddress;

@Service
public class AccountService {

    private static final int MAX_NUMBER_ATTEMPTS = 5;

    private final AccountRepository accountRepository;
    private final CustomerService customerService;
    private final AccountNumberGenerator numberGenerator;

    public AccountService(AccountRepository accountRepository,
                          CustomerService customerService,
                          AccountNumberGenerator numberGenerator) {
        this.accountRepository = accountRepository;
        this.customerService = customerService;
        this.numberGenerator = numberGenerator;
    }

    @Transactional
    public Account open(UUID customerId, String handle, Currency currency) {
        Customer customer = customerService.get(customerId);
        if (customer.getKycStatus() == KycStatus.REJECTED) {
            throw new BusinessRuleException("KYC_REJECTED",
                    "Accounts cannot be opened for a customer whose identity check was rejected");
        }

        PaymentAddress address = PaymentAddress.ofHandle(handle);
        if (accountRepository.existsByPaymentAddress(address.value())) {
            throw new ConflictException("PAYMENT_ADDRESS_TAKEN",
                    "This payment address is already in use");
        }

        Account account = new Account(customerId, nextFreeAccountNumber(), address, currency);
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Account get(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id.toString()));
    }

    @Transactional(readOnly = true)
    public Account getByPaymentAddress(String rawAddress) {
        PaymentAddress address = new PaymentAddress(rawAddress);
        return accountRepository.findByPaymentAddress(address.value())
                .orElseThrow(() -> new ResourceNotFoundException("Account", address.value()));
    }

    private String nextFreeAccountNumber() {
        for (int attempt = 0; attempt < MAX_NUMBER_ATTEMPTS; attempt++) {
            String candidate = numberGenerator.next();
            if (accountRepository.findByAccountNumber(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique account number");
    }
}