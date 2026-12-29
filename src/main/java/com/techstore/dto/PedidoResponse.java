package com.techstore.dto;

import com.techstore.model.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id,
        StatusPedido status,
        BigDecimal valorTotal,
        Instant criadoEm,
        String clienteEmail,
        String formaPagamento,
        EnderecoResponse enderecoEntrega,
        List<ItemPedidoResponse> itens) {
}
