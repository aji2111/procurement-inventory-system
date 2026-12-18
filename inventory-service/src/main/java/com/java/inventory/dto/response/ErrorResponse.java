package com.java.inventory.dto.response;

public record ErrorResponse(int status, String code, String message) {}