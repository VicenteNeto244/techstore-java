package com.techstore.controller;

import com.techstore.dto.CartaoRequest;
import com.techstore.dto.CartaoResponse;
import com.techstore.service.CartaoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/cartoes")
@RequiredArgsConstructor
public class CartaoController {

    private final CartaoService service;

    @GetMapping
    public List<CartaoResponse> listar(Authentication autenticacao) {
        return service.listar(autenticacao.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartaoResponse criar(Authentication autenticacao, @Valid @RequestBody CartaoRequest request) {
        return service.criar(autenticacao.getName(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Authentication autenticacao, @PathVariable Long id) {
        service.excluir(autenticacao.getName(), id);
    }
}
