package com.nexuspay.common.exception;

public class ResourceNotFoundException extends NexusPayException {
	public ResourceNotFoundException(String resource, String id) {
		super("RESOURCE_NOT_FOUND", resource + " not found: " + id);
	}
}
