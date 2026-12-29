package com.techstore.service;

import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Transforma o e-mail que vem do token JWT no usuário do banco. */
@Component
@RequiredArgsConstructor
public class UsuarioLogado {

    private final UsuarioRepository usuarioRepository;

    public Usuario buscar(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }
}
