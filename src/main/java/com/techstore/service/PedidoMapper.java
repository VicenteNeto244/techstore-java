package com.techstore.service;

import com.techstore.dto.EnderecoResponse;
import com.techstore.dto.ItemPedidoResponse;
import com.techstore.dto.PedidoResponse;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.Pedido;
import java.math.BigDecimal;
import java.util.List;

/** Converte Pedido em PedidoResponse. Precisa rodar dentro de uma transação (carrega itens do banco). */
public final class PedidoMapper {

    private PedidoMapper() {
    }

    public static PedidoResponse paraResponse(Pedido pedido) {
        List<ItemPedidoResponse> itens = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponse(
                        item.getProduto().getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()))))
                .toList();

        EnderecoEntrega e = pedido.getEnderecoEntrega();
        EnderecoResponse endereco = new EnderecoResponse(
                e.getId(), e.getCep(), e.getCidade(), e.getRua(), e.getNumero(),
                e.getComplemento(), e.getBairro(), e.getEstado());

        return new PedidoResponse(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getCriadoEm(),
                pedido.getUsuario().getEmail(),
                pedido.getFormaPagamento().getNome(),
                endereco,
                itens);
    }
}
