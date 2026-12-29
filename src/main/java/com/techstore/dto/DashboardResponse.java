package com.techstore.dto;

import com.techstore.model.StatusPedido;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        BigDecimal totalVendas,
        long totalPedidos,
        BigDecimal ticketMedio,
        Map<StatusPedido, Long> pedidosPorStatus,
        List<ProdutoVendidoResponse> maisVendidos,
        List<EstoqueBaixoResponse> estoqueBaixo,
        List<VendaMesResponse> vendasPorMes) {
}
