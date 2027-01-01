package com.nexuspay.common.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PaymentAddressTest {

    @Test
    void acceptsValidAddress() {
        assertThat(new PaymentAddress("vaibhav@nexus").value()).isEqualTo("vaibhav@nexus");
    }

    @Test
    void normalisesCaseAndOuterSpaces() {
        assertThat(new PaymentAddress("  Vaibhav.K@NEXUS ").value()).isEqualTo("vaibhav.k@nexus");
    }

    @Test
    void buildsFromHandle() {
        assertThat(PaymentAddress.ofHandle("shop_1").value()).isEqualTo("shop_1@nexus");
    }

    @Test
    void acceptsBoundaryLengths() {
        assertThat(PaymentAddress.ofHandle("abc").value()).isEqualTo("abc@nexus");
        assertThat(PaymentAddress.ofHandle("a".repeat(30)).value()).hasSize(36);
    }

    @Test
    void rejectsTooLongHandle() {
        assertThatThrownBy(() -> PaymentAddress.ofHandle("a".repeat(31)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab@nexus", "vaibhav@upi", "vaibhav", "va ibhav@nexus", "vaibhav!@nexus", "@nexus", ""})
    void rejectsInvalidAddresses(String input) {
        assertThatThrownBy(() -> new PaymentAddress(input))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> new PaymentAddress(null))
            .isInstanceOf(NullPointerException.class);
    }
}