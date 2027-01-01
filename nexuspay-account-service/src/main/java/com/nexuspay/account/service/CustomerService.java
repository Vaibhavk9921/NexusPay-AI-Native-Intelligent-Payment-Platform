package com.nexuspay.account.service;

import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.repository.CustomerRepository;
import com.nexuspay.common.exception.ConflictException;
import com.nexuspay.common.exception.ResourceNotFoundException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Customer create(String fullName, String email, String phone) {
        String normalisedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (customerRepository.existsByEmail(normalisedEmail)) {
            throw new ConflictException("EMAIL_ALREADY_REGISTERED",
                    "A customer with this email already exists");
        }
        return customerRepository.save(new Customer(fullName.trim(), normalisedEmail, phone));
    }

    @Transactional(readOnly = true)
    public Customer get(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id.toString()));
    }
}