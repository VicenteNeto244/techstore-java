package com.techstore.controller;

import com.techstore.dto.AtualizarStatusRequest;
import com.techstore.dto.PedidoResponse;
import com.techstore.model.StatusPedido;
import com.techstore.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Rotas /api/admin/** exigem o papel ADMIN (regra no SecurityConfig). */
@RestController
@RequestMapping("/api/admin/pedidos")
@RequiredArgsConstructor
public class AdminPedidoController {

    private final PedidoService service;

    // GET /api/admin/pedidos                -> todos
    // GET /api/admin/pedidos?status=PAGO    -> só os pagos
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) StatusPedido status) {
        return service.listarTodos(status);
    }

    @PatchMapping("/{id}/status")
    public PedidoResponse atualizarStatus(@PathVariable Long id, @Valid @RequestBody AtualizarStatusRequest request) {
        return service.atualizarStatus(id, request.status());
    }
}
