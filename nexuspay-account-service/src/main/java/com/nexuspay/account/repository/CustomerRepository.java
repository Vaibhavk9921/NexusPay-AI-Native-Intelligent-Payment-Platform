package com.nexuspay.account.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexuspay.account.domain.Customer;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

	boolean existsByEmail(String email);

	Optional<Customer> findByEmail(String email);
}