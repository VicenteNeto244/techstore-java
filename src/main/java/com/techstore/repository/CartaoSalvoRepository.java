package com.techstore.repository;

import com.techstore.model.CartaoSalvo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartaoSalvoRepository extends JpaRepository<CartaoSalvo, Long> {

    List<CartaoSalvo> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<CartaoSalvo> findByIdAndUsuarioId(Long id, Long usuarioId);
}
