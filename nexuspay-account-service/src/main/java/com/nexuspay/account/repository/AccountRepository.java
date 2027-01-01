package com.nexuspay.account.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexuspay.account.domain.Account;

public interface AccountRepository extends JpaRepository<Account, UUID> {

	Optional<Account> findByPaymentAddress(String paymentAddress);

	Optional<Account> findByAccountNumber(String accountNumber);

	List<Account> findByCustomerId(UUID customerId);

	boolean existsByPaymentAddress(String paymentAddress);
}