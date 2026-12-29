package com.techstore.controller;

import com.techstore.dto.ProdutoResponse;
import com.techstore.service.FavoritoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService service;

    @GetMapping
    public List<ProdutoResponse> listar(Authentication autenticacao) {
        return service.listar(autenticacao.getName());
    }

    // PUT porque é idempotente: repetir a chamada deixa o sistema no mesmo estado.
    @PutMapping("/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void adicionar(Authentication autenticacao, @PathVariable Long produtoId) {
        service.adicionar(autenticacao.getName(), produtoId);
    }

    @DeleteMapping("/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(Authentication autenticacao, @PathVariable Long produtoId) {
        service.remover(autenticacao.getName(), produtoId);
    }
}
