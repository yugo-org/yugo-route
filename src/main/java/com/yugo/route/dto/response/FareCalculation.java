package com.yugo.route.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class FareCalculation {
    private BigDecimal amount;
    private String currency = "NPR";

    public FareCalculation(BigDecimal amount) {
        this.amount = amount;
    }
}