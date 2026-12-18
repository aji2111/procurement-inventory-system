package com.java.procurement.dto.response;

public record ErrorResponse(int status, String code, String message) {}