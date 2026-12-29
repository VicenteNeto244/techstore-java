package com.techstore.repository;

import com.techstore.model.CarrinhoItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarrinhoItemRepository extends JpaRepository<CarrinhoItem, Long> {

    @EntityGraph(attributePaths = "produto")
    List<CarrinhoItem> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<CarrinhoItem> findByUsuarioIdAndProdutoId(Long usuarioId, Long produtoId);

    void deleteByUsuarioId(Long usuarioId);
}
