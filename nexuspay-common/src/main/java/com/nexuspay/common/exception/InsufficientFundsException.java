package com.nexuspay.common.exception;

public class InsufficientFundsException extends NexusPayException {
	public InsufficientFundsException(String accountId) {
		super("INSUFFICIENT_FUNDS", "Insufficient funds in account " + accountId);
	}
}