package com.cfs.paymentsystem.dto;

public record CreateOrderRequest(

        String studentName,
        String email,
        String courseId
)
{

}
