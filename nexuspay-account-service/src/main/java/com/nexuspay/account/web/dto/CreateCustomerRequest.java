package com.nexuspay.account.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 150)
        String fullName,

        @NotBlank @Email @Size(max = 254)
        String email,

        @Pattern(regexp = "^\\+?[0-9]{7,15}$",
                 message = "phone must contain 7 to 15 digits, optionally starting with +")
        String phone) {
}