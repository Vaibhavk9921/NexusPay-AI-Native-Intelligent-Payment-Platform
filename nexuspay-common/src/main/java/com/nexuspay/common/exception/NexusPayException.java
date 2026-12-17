
package com.nexuspay.common.exception;

public abstract class NexusPayException extends RuntimeException {
	private final String errorCode;

	protected NexusPayException(String errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public String getErrorCode() {
		return errorCode;
	}
}