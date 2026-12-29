package com.techstore.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long produtoId,
        String nome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal) {
}
