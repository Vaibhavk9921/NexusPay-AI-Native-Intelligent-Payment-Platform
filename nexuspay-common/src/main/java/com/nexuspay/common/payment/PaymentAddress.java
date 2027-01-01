package com.nexuspay.common.payment;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A payment address such as "vaibhav@nexus".
 * Rule: 3 to 30 of lowercase letters, digits, dot, hyphen or underscore, then "@nexus".
 */
public record PaymentAddress(String value) {

    public static final String SUFFIX = "@nexus";
    private static final Pattern RULE = Pattern.compile("^[a-z0-9._-]{3,30}@nexus$");

    public PaymentAddress {
        Objects.requireNonNull(value, "payment address must not be null");
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!RULE.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Invalid payment address. Use 3 to 30 letters, digits, dots, hyphens or underscores, followed by " + SUFFIX);
        }
    }

    public static PaymentAddress ofHandle(String handle) {
        return new PaymentAddress(handle + SUFFIX);
    }
}