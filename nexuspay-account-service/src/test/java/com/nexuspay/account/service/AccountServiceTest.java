
package com.nexuspay.account.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nexuspay.account.domain.Account;
import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.repository.AccountRepository;
import com.nexuspay.common.exception.BusinessRuleException;
import com.nexuspay.common.exception.ConflictException;
import com.nexuspay.common.exception.ResourceNotFoundException;
import com.nexuspay.common.payment.PaymentAddress;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    private static final Currency INR = Currency.getInstance("INR");

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private AccountNumberGenerator numberGenerator;

    @InjectMocks
    private AccountService accountService;

    private Customer newCustomer() {
        return new Customer("Asha Rao", "asha@example.com", null);
    }

    @Test
    void opensAccountWithPaymentAddress() {
        Customer customer = newCustomer();
        when(customerService.get(customer.getId())).thenReturn(customer);
        when(accountRepository.existsByPaymentAddress("asha@nexus")).thenReturn(false);
        when(numberGenerator.next()).thenReturn("NX000000000001");
        when(accountRepository.findByAccountNumber("NX000000000001")).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account account = accountService.open(customer.getId(), "asha", INR);

        assertThat(account.getPaymentAddress()).isEqualTo("asha@nexus");
        assertThat(account.getAccountNumber()).isEqualTo("NX000000000001");
        assertThat(account.getCurrency()).isEqualTo("INR");
        assertThat(account.isActive()).isTrue();
    }

    @Test
    void rejectsAddressAlreadyTaken() {
        Customer customer = newCustomer();
        when(customerService.get(customer.getId())).thenReturn(customer);
        when(accountRepository.existsByPaymentAddress("asha@nexus")).thenReturn(true);

        assertThatThrownBy(() -> accountService.open(customer.getId(), "asha", INR))
                .isInstanceOf(ConflictException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void rejectsCustomerWhoseKycWasRejected() {
        Customer customer = newCustomer();
        customer.markKycRejected();
        when(customerService.get(customer.getId())).thenReturn(customer);

        assertThatThrownBy(() -> accountService.open(customer.getId(), "asha", INR))
                .isInstanceOf(BusinessRuleException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void retriesWhenGeneratedAccountNumberAlreadyExists() {
        Customer customer = newCustomer();
        Account existing = new Account(UUID.randomUUID(), "NX000000000001",
                PaymentAddress.ofHandle("other"), INR);
        when(customerService.get(customer.getId())).thenReturn(customer);
        when(accountRepository.existsByPaymentAddress("asha@nexus")).thenReturn(false);
        when(numberGenerator.next()).thenReturn("NX000000000001", "NX000000000002");
        when(accountRepository.findByAccountNumber("NX000000000001")).thenReturn(Optional.of(existing));
        when(accountRepository.findByAccountNumber("NX000000000002")).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account account = accountService.open(customer.getId(), "asha", INR);

        assertThat(account.getAccountNumber()).isEqualTo("NX000000000002");
    }

    @Test
    void findsAccountByAddressIgnoringCaseAndSpaces() {
        Account account = new Account(UUID.randomUUID(), "NX000000000001",
                PaymentAddress.ofHandle("asha"), INR);
        when(accountRepository.findByPaymentAddress("asha@nexus")).thenReturn(Optional.of(account));

        assertThat(accountService.getByPaymentAddress("  Asha@NEXUS ")).isSameAs(account);
    }

    @Test
    void throwsNotFoundForUnknownAddress() {
        when(accountRepository.findByPaymentAddress("ghost@nexus")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getByPaymentAddress("ghost@nexus"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}