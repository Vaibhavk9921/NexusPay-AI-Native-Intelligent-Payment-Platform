package com.nexuspay.account.domain;

import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.nexuspay.common.payment.PaymentAddress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "accounts")
public class Account {

	@Id
	private UUID id;

	@Column(name = "customer_id", nullable = false)
	private UUID customerId;

	@Column(name = "account_number", nullable = false, unique = true, length = 20)
	private String accountNumber;

	@Column(name = "payment_address", nullable = false, unique = true, length = 60)
	private String paymentAddress;

	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(nullable = false, length = 3)
	private String currency;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AccountStatus status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	private Long version;

	protected Account() {
		// required by JPA
	}

	public Account(UUID customerId, String accountNumber, PaymentAddress address, Currency currency) {
		this.id = UUID.randomUUID();
		this.customerId = customerId;
		this.accountNumber = accountNumber;
		this.paymentAddress = address.value();
		this.currency = currency.getCurrencyCode();
		this.status = AccountStatus.ACTIVE;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	public void freeze() {
		requireNotClosed();
		this.status = AccountStatus.FROZEN;
	}

	public void unfreeze() {
		if (status != AccountStatus.FROZEN) {
			throw new IllegalStateException("Only a frozen account can be unfrozen");
		}
		this.status = AccountStatus.ACTIVE;
	}

	public void close() {
		this.status = AccountStatus.CLOSED;
	}

	public boolean isActive() {
		return status == AccountStatus.ACTIVE;
	}

	private void requireNotClosed() {
		if (status == AccountStatus.CLOSED) {
			throw new IllegalStateException("A closed account cannot be changed");
		}
	}

	@PreUpdate
	void touch() {
		this.updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public UUID getCustomerId() {
		return customerId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public String getPaymentAddress() {
		return paymentAddress;
	}

	public String getCurrency() {
		return currency;
	}

	public AccountStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public Long getVersion() {
		return version;
	}
}