package com.nexuspay.common.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

	public Money {
		Objects.requireNonNull(amount, "amount must not be null");
		Objects.requireNonNull(currency, "currency must not be null");

		int scale = currency.getDefaultFractionDigits();
		if (scale < 0) {
			throw new IllegalArgumentException("Unsupported currency: " + currency);
		}
		// Reject, never silently round: 10.005 INR is a bug upstream, not something to
		// hide.
		if (amount.stripTrailingZeros().scale() > scale) {
			throw new IllegalArgumentException(
					"Amount " + amount + " has more than " + scale + " decimals for " + currency);
		}
		amount = amount.setScale(scale, RoundingMode.UNNECESSARY); // normalise:
																	// 10
																	// ->
																	// 10.00
	}

	public static Money of(String amount, String currencyCode) {
		return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
	}

	public static Money zero(Currency currency) {
		return new Money(BigDecimal.ZERO, currency);
	}

	public Money add(Money other) {
		requireSameCurrency(other);
		return new Money(amount.add(other.amount), currency);
	}

	public Money subtract(Money other) {
		requireSameCurrency(other);
		return new Money(amount.subtract(other.amount), currency);
	}

	public Money multiply(BigDecimal factor, RoundingMode mode) {
		BigDecimal result = amount.multiply(factor).setScale(currency.getDefaultFractionDigits(), mode);
		return new Money(result, currency);
	}

	public Money negate() {
		return new Money(amount.negate(), currency);
	}

	public boolean isPositive() {
		return amount.signum() > 0;
	}

	public boolean isNegative() {
		return amount.signum() < 0;
	}

	public boolean isZero() {
		return amount.signum() == 0;
	}

	@Override
	public int compareTo(Money other) {
		requireSameCurrency(other);
		return amount.compareTo(other.amount);
	}

	private void requireSameCurrency(Money other) {
		if (!currency.equals(other.currency)) {
			throw new IllegalArgumentException("Currency mismatch: " + currency + " vs " + other.currency);
		}
	}
}