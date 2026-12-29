package com.techstore.dto;

import com.techstore.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotNull(message = "O novo status é obrigatório.")
        StatusPedido status) {
}
