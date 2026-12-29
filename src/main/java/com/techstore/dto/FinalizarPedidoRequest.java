package com.techstore.dto;

import jakarta.validation.constraints.NotNull;

/** O pedido é montado a partir do carrinho do usuário. Itens, preços e total NÃO vêm do cliente. */
public record FinalizarPedidoRequest(
        @NotNull(message = "A forma de pagamento é obrigatória.")
        Long formaPagamentoId,

        @NotNull(message = "O endereço de entrega é obrigatório.")
        Long enderecoEntregaId) {
}
