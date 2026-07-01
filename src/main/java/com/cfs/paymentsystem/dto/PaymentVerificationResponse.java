package com.cfs.paymentsystem.dto;

public record PaymentVerificationResponse(

        boolean verified,
        String message
) {
}
