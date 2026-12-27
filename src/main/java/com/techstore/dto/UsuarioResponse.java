package com.techstore.dto;

import com.techstore.model.Papel;

/** Dados públicos do usuário. A senha (nem o hash) nunca sai na API. */
public record UsuarioResponse(Long id, String nome, String email, Papel papel) {
}
