package com.techstore.repository;

import com.techstore.model.EnderecoEntrega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoEntregaRepository extends JpaRepository<EnderecoEntrega, Long> {

    List<EnderecoEntrega> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    // Busca pelo id E pelo dono: assim um usuário nunca enxerga o endereço de outro.
    Optional<EnderecoEntrega> findByIdAndUsuarioId(Long id, Long usuarioId);
}
