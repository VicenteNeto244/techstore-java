package com.techstore.dto;

import java.math.BigDecimal;

/** Vendas de um mês. O campo "mes" segue o formato AAAA-MM (ex.: 2026-12). */
public record VendaMesResponse(String mes, BigDecimal total, long pedidos) {
}
