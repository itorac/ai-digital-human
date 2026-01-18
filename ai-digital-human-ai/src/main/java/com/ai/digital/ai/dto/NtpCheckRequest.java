package com.ai.digital.ai.dto;

public record NtpCheckRequest(
        String ntpServer,
        long thresholdMillis
) {}
