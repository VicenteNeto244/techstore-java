package com.techstore.repository;

import com.techstore.model.Produto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
