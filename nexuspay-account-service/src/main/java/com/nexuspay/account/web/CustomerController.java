package com.nexuspay.account.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexuspay.account.domain.Customer;
import com.nexuspay.account.service.CustomerService;
import com.nexuspay.account.web.dto.CreateCustomerRequest;
import com.nexuspay.account.web.dto.CustomerResponse;
import com.nexuspay.common.api.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = customerService.create(request.fullName(), request.email(), request.phone());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(CustomerResponse.from(customer)));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(CustomerResponse.from(customerService.get(id)));
    }
}