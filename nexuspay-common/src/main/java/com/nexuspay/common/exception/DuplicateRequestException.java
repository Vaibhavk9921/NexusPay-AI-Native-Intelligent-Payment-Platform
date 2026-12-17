package com.nexuspay.common.exception;

public class DuplicateRequestException extends NexusPayException {
	public DuplicateRequestException(String idempotencyKey) {
		super("DUPLICATE_REQUEST", "Request already processed: " + idempotencyKey);
	}
}