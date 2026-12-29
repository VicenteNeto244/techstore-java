package com.techstore.service;

import com.techstore.dto.DashboardResponse;
import com.techstore.dto.EstoqueBaixoResponse;
import com.techstore.dto.ProdutoVendidoResponse;
import com.techstore.dto.VendaMesResponse;
import com.techstore.model.Pedido;
import com.techstore.model.StatusPedido;
import com.techstore.repository.PedidoRepository;
import com.techstore.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Métricas para o painel do administrador. Pedidos cancelados não contam como venda. */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final ZoneId ZONA = ZoneId.of("America/Fortaleza");
    private static final int MESES = 6;
    private static final int LIMITE_ESTOQUE_BAIXO = 5;
    private static final int TOP_PRODUTOS = 5;

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public DashboardResponse montar() {
        BigDecimal soma = pedidoRepository.somaValorExceto(StatusPedido.CANCELADO);
        BigDecimal totalVendas = soma == null ? BigDecimal.ZERO : soma;
        long totalPedidos = pedidoRepository.countByStatusNot(StatusPedido.CANCELADO);

        BigDecimal ticketMedio = totalPedidos == 0
                ? BigDecimal.ZERO
                : totalVendas.divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP);

        return new DashboardResponse(
                totalVendas,
                totalPedidos,
                ticketMedio,
                pedidosPorStatus(),
                maisVendidos(),
                estoqueBaixo(),
                vendasPorMes());
    }

    private Map<StatusPedido, Long> pedidosPorStatus() {
        Map<StatusPedido, Long> resultado = new EnumMap<>(StatusPedido.class);
        for (StatusPedido status : StatusPedido.values()) {
            resultado.put(status, 0L); // todos os status aparecem, mesmo com zero pedidos
        }
        for (Object[] linha : pedidoRepository.contarPorStatus()) {
            resultado.put((StatusPedido) linha[0], ((Number) linha[1]).longValue());
        }
        return resultado;
    }

    private List<ProdutoVendidoResponse> maisVendidos() {
        return pedidoRepository.maisVendidos(StatusPedido.CANCELADO, PageRequest.of(0, TOP_PRODUTOS)).stream()
                .map(linha -> new ProdutoVendidoResponse(
                        ((Number) linha[0]).longValue(),
                        (String) linha[1],
                        ((Number) linha[2]).longValue()))
                .toList();
    }

    private List<EstoqueBaixoResponse> estoqueBaixo() {
        return produtoRepository.findTop5ByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(
                        LIMITE_ESTOQUE_BAIXO).stream()
                .map(produto -> new EstoqueBaixoResponse(
                        produto.getId(), produto.getNome(), produto.getQuantidadeEstoque()))
                .toList();
    }

    // Agrupa por mês no Java (e não em SQL), para funcionar igual em qualquer banco e ser fácil de testar.
    private List<VendaMesResponse> vendasPorMes() {
        YearMonth atual = YearMonth.now(ZONA);
        Instant desde = atual.minusMonths(MESES - 1L).atDay(1).atStartOfDay(ZONA).toInstant();

        Map<YearMonth, BigDecimal> totais = new TreeMap<>();
        Map<YearMonth, Long> quantidades = new TreeMap<>();
        for (int i = MESES - 1; i >= 0; i--) {
            YearMonth mes = atual.minusMonths(i);
            totais.put(mes, BigDecimal.ZERO);
            quantidades.put(mes, 0L);
        }

        List<Pedido> pedidos = pedidoRepository.findByStatusNotAndCriadoEmGreaterThanEqual(
                StatusPedido.CANCELADO, desde);
        for (Pedido pedido : pedidos) {
            YearMonth mes = YearMonth.from(pedido.getCriadoEm().atZone(ZONA));
            if (totais.containsKey(mes)) {
                totais.merge(mes, pedido.getValorTotal(), BigDecimal::add);
                quantidades.merge(mes, 1L, Long::sum);
            }
        }

        return totais.entrySet().stream()
                .map(entrada -> new VendaMesResponse(
                        entrada.getKey().toString(), entrada.getValue(), quantidades.get(entrada.getKey())))
                .toList();
    }
}
