package com.nexuspay.common.exception;

import com.nexuspay.common.exception.NexusPayException;

public class ConflictException extends NexusPayException {

	public ConflictException(String errorCode, String message) {
		super(errorCode, message);
	}
}