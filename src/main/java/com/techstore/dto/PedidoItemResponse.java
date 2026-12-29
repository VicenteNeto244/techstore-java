package com.techstore.dto;

import java.math.BigDecimal;

public record PedidoItemResponse(
        Long produtoId,
        String nomeProduto,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal) {
}
