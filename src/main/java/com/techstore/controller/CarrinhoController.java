package com.techstore.controller;

import com.techstore.dto.CarrinhoItemRequest;
import com.techstore.dto.CarrinhoResponse;
import com.techstore.service.CarrinhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/carrinho")
@RequiredArgsConstructor
public class CarrinhoController {

    private final CarrinhoService service;

    @GetMapping
    public CarrinhoResponse listar(Authentication autenticacao) {
        return service.listar(autenticacao.getName());
    }

    @PutMapping("/itens/{produtoId}")
    public CarrinhoResponse definirQuantidade(Authentication autenticacao, @PathVariable Long produtoId,
                                              @Valid @RequestBody CarrinhoItemRequest request) {
        return service.definirQuantidade(autenticacao.getName(), produtoId, request);
    }

    @DeleteMapping("/itens/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(Authentication autenticacao, @PathVariable Long produtoId) {
        service.remover(autenticacao.getName(), produtoId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void limpar(Authentication autenticacao) {
        service.limpar(autenticacao.getName());
    }
}
