package com.techstore.dto;

import com.techstore.model.Papel;
import java.time.LocalDate;

public record PerfilResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento,
        String telefone,
        String genero,
        Papel papel) {
}
