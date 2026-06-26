package com.poc.command.tools;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

//public record CreateOrderRequest(
//        @NotBlank String customerId,
//        @NotNull @DecimalMin(value = "0.01") BigDecimal totalAmount,
//        @NotNull String createdBy
//) {
//}

public class CreateOrderRequest {
    @NotBlank
    String customerId;

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal totalAmount;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

}