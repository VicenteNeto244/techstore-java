package com.techstore.controller;

import com.techstore.dto.FinalizarPedidoRequest;
import com.techstore.dto.PedidoResponse;
import com.techstore.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse finalizar(Authentication autenticacao, @Valid @RequestBody FinalizarPedidoRequest request) {
        return service.finalizar(autenticacao.getName(), request);
    }

    @GetMapping
    public List<PedidoResponse> listar(Authentication autenticacao) {
        return service.listarDoUsuario(autenticacao.getName());
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(Authentication autenticacao, @PathVariable Long id) {
        return service.buscarDoUsuario(autenticacao.getName(), id);
    }

    @PostMapping("/{id}/cancelar")
    public PedidoResponse cancelar(Authentication autenticacao, @PathVariable Long id) {
        return service.cancelar(autenticacao.getName(), id);
    }
}
