package com.nexuspay.common.money;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

	@Test
	void normalisesScale() {
		assertThat(Money.of("10", "INR")).isEqualTo(Money.of("10.00", "INR"));
	}

	@Test
	void addsWithoutFloatingPointError() {
		Money sum = Money.of("0.10", "USD").add(Money.of("0.20", "USD"));
		assertThat(sum).isEqualTo(Money.of("0.30", "USD"));
	}

	@Test
	void rejectsTooManyDecimals() {
		assertThatThrownBy(() -> Money.of("10.005", "INR")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void rejectsCurrencyMismatch() {
		assertThatThrownBy(() -> Money.of("1", "INR").add(Money.of("1", "USD")))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("mismatch");
	}

	@Test
	void multiplyRoundsExplicitly() {
		Money fee = Money.of("100.00", "INR").multiply(new BigDecimal("0.0175"), RoundingMode.HALF_EVEN);
		assertThat(fee).isEqualTo(Money.of("1.75", "INR"));
	}

	@Test
	void zeroDecimalCurrencyWorks() {
		assertThat(Money.of("500", "JPY").amount().scale()).isZero();
	}
}