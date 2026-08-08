package org.example.adapters.in.web;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    private BigDecimal value;
    private Long payer;
    private Long payee;
}
