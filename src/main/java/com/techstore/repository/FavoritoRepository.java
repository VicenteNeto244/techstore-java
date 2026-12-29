package com.techstore.repository;

import com.techstore.model.Favorito;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    @EntityGraph(attributePaths = {"produto", "produto.categoria", "produto.subCategoria"})
    List<Favorito> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    boolean existsByUsuarioIdAndProdutoId(Long usuarioId, Long produtoId);

    Optional<Favorito> findByUsuarioIdAndProdutoId(Long usuarioId, Long produtoId);
}
