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
     * Decrements stock only when enough remains. The condition and update run as
     * one SQL statement, so concurrent orders cannot oversell a product.
     */
    @Modifying
    @Query("""
            update Produto p
               set p.quantidadeEstoque = p.quantidadeEstoque - :quantidade
             where p.id = :produtoId
               and p.quantidadeEstoque >= :quantidade
            """)
    int deduzirEstoqueSeDisponivel(
            @Param("produtoId") Long produtoId, @Param("quantidade") int quantidade);

    @Query("select p.quantidadeEstoque from Produto p where p.id = :produtoId")
    Optional<Integer> buscarEstoqueAtual(@Param("produtoId") Long produtoId);
}
