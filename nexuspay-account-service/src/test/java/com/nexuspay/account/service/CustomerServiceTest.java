package com.nexuspay.account.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.domain.KycStatus;
import com.nexuspay.account.repository.CustomerRepository;
import com.nexuspay.common.exception.ConflictException;
import com.nexuspay.common.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createsCustomerWithNormalisedEmailAndPendingKyc() {
        when(customerRepository.existsByEmail("a@b.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer created = customerService.create("Asha Rao", "  A@B.com ", "+919999999999");

        assertThat(created.getEmail()).isEqualTo("a@b.com");
        assertThat(created.getKycStatus()).isEqualTo(KycStatus.PENDING);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(customerRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create("Asha Rao", "a@b.com", null))
                .isInstanceOf(ConflictException.class);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void throwsNotFoundForUnknownCustomer() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.get(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}