package com.techstore.controller;

import com.techstore.dto.EnderecoRequest;
import com.techstore.dto.EnderecoResponse;
import com.techstore.service.EnderecoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/enderecos")
@RequiredArgsConstructor
public class EnderecoController {

    private final EnderecoService service;

    @GetMapping
    public List<EnderecoResponse> listar(Authentication autenticacao) {
        return service.listar(autenticacao.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnderecoResponse criar(Authentication autenticacao, @Valid @RequestBody EnderecoRequest request) {
        return service.criar(autenticacao.getName(), request);
    }

    @PutMapping("/{id}")
    public EnderecoResponse atualizar(Authentication autenticacao, @PathVariable Long id,
                                      @Valid @RequestBody EnderecoRequest request) {
        return service.atualizar(autenticacao.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Authentication autenticacao, @PathVariable Long id) {
        service.excluir(autenticacao.getName(), id);
    }
}
