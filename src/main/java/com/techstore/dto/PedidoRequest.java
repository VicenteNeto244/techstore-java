package com.techstore.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Creates an order from the authenticated user's cart. The amount is deliberately
 * absent: it is calculated from the product prices stored by the server.
 */
public record PedidoRequest(
        @NotNull(message = "A forma de pagamento é obrigatória.")
        Long formaPagamentoId,
        @NotNull(message = "O endereço de entrega é obrigatório.")
        Long enderecoEntregaId) {
}
