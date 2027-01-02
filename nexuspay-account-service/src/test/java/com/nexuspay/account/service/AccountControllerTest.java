package com.nexuspay.account.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Currency;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.nexuspay.account.domain.Account;
import com.nexuspay.account.web.AccountController;
import com.nexuspay.account.web.GlobalExceptionHandler;
import com.nexuspay.common.exception.BusinessRuleException;
import com.nexuspay.common.exception.ConflictException;
import com.nexuspay.common.exception.ResourceNotFoundException;
import com.nexuspay.common.payment.PaymentAddress;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    private static final Currency INR = Currency.getInstance("INR");

    @Mock
    private AccountService accountService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AccountController(accountService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Account sampleAccount(UUID customerId) {
        return new Account(customerId, "NX000000000001", PaymentAddress.ofHandle("asha"), INR);
    }

    private String openBody(UUID customerId, String currency) {
        return """
                {"customerId":"%s","handle":"asha","currency":"%s"}
                """.formatted(customerId, currency);
    }

    @Test
    void opensAccount() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(accountService.open(eq(customerId), eq("asha"), eq(INR))).thenReturn(sampleAccount(customerId));

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(openBody(customerId, "INR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.paymentAddress").value("asha@nexus"))
                .andExpect(jsonPath("$.data.currency").value("INR"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void rejectsUnknownCurrencyCode() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(openBody(UUID.randomUUID(), "ZZZ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));

        verifyNoInteractions(accountService);
    }

    @Test
    void returns409WhenAddressTaken() throws Exception {
        when(accountService.open(any(), any(), any()))
                .thenThrow(new ConflictException("PAYMENT_ADDRESS_TAKEN", "This payment address is already in use"));

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(openBody(UUID.randomUUID(), "INR")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("PAYMENT_ADDRESS_TAKEN"));
    }

    @Test
    void returns422WhenKycRejected() throws Exception {
        when(accountService.open(any(), any(), any()))
                .thenThrow(new BusinessRuleException("KYC_REJECTED", "Identity check was rejected"));

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(openBody(UUID.randomUUID(), "INR")))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.error.code").value("KYC_REJECTED"));
    }

    @Test
    void looksUpAccountByPaymentAddress() throws Exception {
        when(accountService.getByPaymentAddress("asha@nexus")).thenReturn(sampleAccount(UUID.randomUUID()));

        mockMvc.perform(get("/api/v1/accounts/lookup").param("address", "asha@nexus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentAddress").value("asha@nexus"));
    }

    @Test
    void lookupWithBadAddressReturns400() throws Exception {
        when(accountService.getByPaymentAddress("bad"))
                .thenThrow(new IllegalArgumentException("Invalid payment address"));

        mockMvc.perform(get("/api/v1/accounts/lookup").param("address", "bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
    }

    @Test
    void returns404ForUnknownAccountId() throws Exception {
        UUID id = UUID.randomUUID();
        when(accountService.get(id)).thenThrow(new ResourceNotFoundException("Account", id.toString()));

        mockMvc.perform(get("/api/v1/accounts/" + id))
                .andExpect(status().isNotFound());
    }
}