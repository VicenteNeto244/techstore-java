package com.techstore.repository;

import com.techstore.model.Produto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // @EntityGraph carrega categoria e subcategoria na mesma consulta (evita o problema N+1).
    @Override
    @EntityGraph(attributePaths = {"categoria", "subCategoria"})
    List<Produto> findAll();

    @Override
    @EntityGraph(attributePaths = {"categoria", "subCategoria"})
    Optional<Produto> findById(Long id);

    // O Spring Data gera o SQL a partir do nome do método: "categoria.id = ?".
    @EntityGraph(attributePaths = {"categoria", "subCategoria"})
    List<Produto> findByCategoriaId(Long categoriaId);

    /**
     * Baixa o estoque em uma única instrução SQL atômica: só atualiza se ainda houver quantidade suficiente.
     * Devolve quantas linhas mudaram (0 = estoque insuficiente). Dois clientes comprando ao mesmo tempo
     * nunca deixam o estoque negativo, porque o próprio banco faz a conferência e a baixa juntas.
     */
    @Modifying
    @Query("update Produto p set p.quantidadeEstoque = p.quantidadeEstoque - :quantidade "
            + "where p.id = :id and p.quantidadeEstoque >= :quantidade")
    int baixarEstoque(@Param("id") Long id, @Param("quantidade") int quantidade);

    /** Devolve itens ao estoque (usado no cancelamento de pedidos). */
    @Modifying
    @Query("update Produto p set p.quantidadeEstoque = p.quantidadeEstoque + :quantidade where p.id = :id")
    int reporEstoque(@Param("id") Long id, @Param("quantidade") int quantidade);

    List<Produto> findTop5ByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(Integer limite);
}
