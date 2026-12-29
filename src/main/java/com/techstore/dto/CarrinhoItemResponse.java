package com.techstore.dto;

import java.math.BigDecimal;

public record CarrinhoItemResponse(
        Long produtoId,
        String nome,
        BigDecimal precoUnitario,
        Integer quantidade,
        BigDecimal subtotal) {
}
