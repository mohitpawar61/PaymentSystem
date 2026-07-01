package com.cfs.paymentsystem.model;

public record Course(

        String id,
        String title,
        String description,
        int amountInPaise
) {
}
