package com.nexuspay.common.exception;

public class BusinessRuleException extends NexusPayException {

    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message);
    }
}