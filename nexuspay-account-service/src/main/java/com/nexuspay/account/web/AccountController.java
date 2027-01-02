package com.nexuspay.account.web;

import java.util.Currency;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexuspay.account.domain.Account;
import com.nexuspay.account.service.AccountService;
import com.nexuspay.account.web.dto.AccountResponse;
import com.nexuspay.account.web.dto.OpenAccountRequest;
import com.nexuspay.common.api.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> open(@Valid @RequestBody OpenAccountRequest request) {
        Currency currency = Currency.getInstance(request.currency().toUpperCase(Locale.ROOT));
        Account account = accountService.open(request.customerId(), request.handle(), currency);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(AccountResponse.from(account)));
    }

    @GetMapping("/{id}")
    public ApiResponse<AccountResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(AccountResponse.from(accountService.get(id)));
    }

    @GetMapping("/lookup")
    public ApiResponse<AccountResponse> lookup(@RequestParam String address) {
        return ApiResponse.ok(AccountResponse.from(accountService.getByPaymentAddress(address)));
    }
}