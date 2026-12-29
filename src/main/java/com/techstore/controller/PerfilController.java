package com.techstore.controller;

import com.techstore.dto.AlterarSenhaRequest;
import com.techstore.dto.PerfilRequest;
import com.techstore.dto.PerfilResponse;
import com.techstore.service.PerfilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Tudo em /api/me refere-se ao usuário dono do token: não existe id na URL para trocar. */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService service;

    @GetMapping
    public PerfilResponse buscar(Authentication autenticacao) {
        return service.buscar(autenticacao.getName());
    }

    @PutMapping
    public PerfilResponse atualizar(Authentication autenticacao, @Valid @RequestBody PerfilRequest request) {
        return service.atualizar(autenticacao.getName(), request);
    }

    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(Authentication autenticacao, @Valid @RequestBody AlterarSenhaRequest request) {
        service.alterarSenha(autenticacao.getName(), request);
    }
}
