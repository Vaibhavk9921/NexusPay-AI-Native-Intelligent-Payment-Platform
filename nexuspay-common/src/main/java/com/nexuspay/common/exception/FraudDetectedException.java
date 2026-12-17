package com.nexuspay.common.exception;

public class FraudDetectedException extends NexusPayException {
	public FraudDetectedException(String paymentId, String reason) {
		super("FRAUD_DETECTED", "Payment " + paymentId + " blocked: " + reason);
	}
}