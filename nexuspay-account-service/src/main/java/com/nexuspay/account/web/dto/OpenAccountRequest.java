package com.nexuspay.account.web.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OpenAccountRequest(
        @NotNull
        UUID customerId,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,30}$",
                 message = "handle must be 3 to 30 letters, digits, dots, hyphens or underscores")
        String handle,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$",
                 message = "currency must be a 3-letter code such as INR")
        String currency) {
}