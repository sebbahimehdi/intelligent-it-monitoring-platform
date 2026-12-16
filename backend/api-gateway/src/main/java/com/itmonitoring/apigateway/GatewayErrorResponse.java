package com.itmonitoring.apigateway;

public record GatewayErrorResponse(String timestamp, int status, String error, String message, String path) {
}
