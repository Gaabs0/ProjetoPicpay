package org.example.adapters.in.web;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BalanceRequest {
    private Long id;
    private BigDecimal valor;
}
