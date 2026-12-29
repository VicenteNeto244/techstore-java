package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.techstore.dto.DashboardResponse;
import com.techstore.dto.VendaMesResponse;
import com.techstore.model.Pedido;
import com.techstore.model.Produto;
import com.techstore.model.StatusPedido;
import com.techstore.repository.PedidoRepository;
import com.techstore.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private DashboardService service;

    private Pedido pedido(String valor) {
        Pedido pedido = new Pedido();
        pedido.setValorTotal(new BigDecimal(valor));
        pedido.setCriadoEm(Instant.now());
        pedido.setStatus(StatusPedido.PAGO);
        return pedido;
    }

    @Test
    void semPedidosTudoVemZerado() {
        when(pedidoRepository.somaValorExceto(StatusPedido.CANCELADO)).thenReturn(null);
        when(pedidoRepository.countByStatusNot(StatusPedido.CANCELADO)).thenReturn(0L);
        when(pedidoRepository.contarPorStatus()).thenReturn(new ArrayList<>());
        when(pedidoRepository.maisVendidos(eq(StatusPedido.CANCELADO), any(Pageable.class)))
                .thenReturn(new ArrayList<>());
        when(produtoRepository.findTop5ByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(5))
                .thenReturn(new ArrayList<>());
        when(pedidoRepository.findByStatusNotAndCriadoEmGreaterThanEqual(eq(StatusPedido.CANCELADO), any(Instant.class)))
                .thenReturn(new ArrayList<>());

        DashboardResponse resposta = service.montar();

        assertEquals(0, BigDecimal.ZERO.compareTo(resposta.totalVendas()));
        assertEquals(0, BigDecimal.ZERO.compareTo(resposta.ticketMedio()));
        assertEquals(0L, resposta.totalPedidos());
        assertEquals(StatusPedido.values().length, resposta.pedidosPorStatus().size());
        assertTrue(resposta.pedidosPorStatus().values().stream().allMatch(quantidade -> quantidade == 0L));
        assertEquals(6, resposta.vendasPorMes().size());
    }

    @Test
    void calculaTotaisTicketMedioRankingEVendasDoMes() {
        List<Object[]> porStatus = new ArrayList<>();
        porStatus.add(new Object[] {StatusPedido.PAGO, 2L});
        porStatus.add(new Object[] {StatusPedido.PENDENTE, 1L});

        List<Object[]> ranking = new ArrayList<>();
        ranking.add(new Object[] {1L, "Mouse Gamer", 7L});

        Produto estoqueBaixo = new Produto();
        estoqueBaixo.setId(9L);
        estoqueBaixo.setNome("Cabo USB");
        estoqueBaixo.setQuantidadeEstoque(2);

        when(pedidoRepository.somaValorExceto(StatusPedido.CANCELADO)).thenReturn(new BigDecimal("300.00"));
        when(pedidoRepository.countByStatusNot(StatusPedido.CANCELADO)).thenReturn(3L);
        when(pedidoRepository.contarPorStatus()).thenReturn(porStatus);
        when(pedidoRepository.maisVendidos(eq(StatusPedido.CANCELADO), any(Pageable.class))).thenReturn(ranking);
        when(produtoRepository.findTop5ByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(5))
                .thenReturn(List.of(estoqueBaixo));
        when(pedidoRepository.findByStatusNotAndCriadoEmGreaterThanEqual(eq(StatusPedido.CANCELADO), any(Instant.class)))
                .thenReturn(List.of(pedido("100.00"), pedido("200.00")));

        DashboardResponse resposta = service.montar();

        assertEquals(0, new BigDecimal("300.00").compareTo(resposta.totalVendas()));
        assertEquals(3L, resposta.totalPedidos());
        assertEquals(0, new BigDecimal("100.00").compareTo(resposta.ticketMedio()));
        assertEquals(2L, resposta.pedidosPorStatus().get(StatusPedido.PAGO));
        assertEquals(1L, resposta.pedidosPorStatus().get(StatusPedido.PENDENTE));
        assertEquals(0L, resposta.pedidosPorStatus().get(StatusPedido.ENVIADO));
        assertEquals("Mouse Gamer", resposta.maisVendidos().get(0).nome());
        assertEquals(7L, resposta.maisVendidos().get(0).quantidadeVendida());
        assertEquals("Cabo USB", resposta.estoqueBaixo().get(0).nome());

        // O mês atual é o último da lista e junta os dois pedidos.
        VendaMesResponse mesAtual = resposta.vendasPorMes().get(5);
        assertEquals(YearMonth.now(ZoneId.of("America/Fortaleza")).toString(), mesAtual.mes());
        assertEquals(0, new BigDecimal("300.00").compareTo(mesAtual.total()));
        assertEquals(2L, mesAtual.pedidos());
    }
}
