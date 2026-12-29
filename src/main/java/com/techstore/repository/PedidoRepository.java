package com.techstore.repository;

import com.techstore.model.Pedido;
import com.techstore.model.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"usuario", "formaPagamento", "enderecoEntrega", "itens", "itens.produto"})
    List<Pedido> findByUsuarioIdOrderByCriadoEmDesc(Long usuarioId);

    // Busca pelo id E pelo dono: o cliente nunca enxerga o pedido de outra pessoa.
    @EntityGraph(attributePaths = {"usuario", "formaPagamento", "enderecoEntrega", "itens", "itens.produto"})
    Optional<Pedido> findByIdAndUsuarioId(Long id, Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "formaPagamento", "enderecoEntrega", "itens", "itens.produto"})
    List<Pedido> findAllByOrderByCriadoEmDesc();

    @EntityGraph(attributePaths = {"usuario", "formaPagamento", "enderecoEntrega", "itens", "itens.produto"})
    List<Pedido> findByStatusOrderByCriadoEmDesc(StatusPedido status);

    // ----- Consultas do dashboard -----

    // Pode devolver null quando não há pedidos; o service trata.
    @Query("select sum(p.valorTotal) from Pedido p where p.status <> :status")
    BigDecimal somaValorExceto(@Param("status") StatusPedido status);

    long countByStatusNot(StatusPedido status);

    @Query("select p.status, count(p) from Pedido p group by p.status")
    List<Object[]> contarPorStatus();

    List<Pedido> findByStatusNotAndCriadoEmGreaterThanEqual(StatusPedido status, Instant desde);

    @Query("select i.produto.id, i.produto.nome, sum(i.quantidade) from ItemPedido i "
            + "where i.pedido.status <> :status "
            + "group by i.produto.id, i.produto.nome "
            + "order by sum(i.quantidade) desc")
    List<Object[]> maisVendidos(@Param("status") StatusPedido status, Pageable pageable);
}
