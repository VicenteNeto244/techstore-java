package com.techstore.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A API nunca recebe o número completo do cartão nem o CVV: só os últimos 4 dígitos.
 * Guardar dados completos de cartão exige conformidade PCI-DSS e não é papel deste projeto.
 */
public record CartaoRequest(
        @NotBlank(message = "O nome do titular é obrigatório.")
        @Size(max = 100, message = "O nome do titular deve ter no máximo 100 caracteres.")
        String nomeTitular,

        @NotBlank(message = "A bandeira é obrigatória.")
        @Size(max = 30, message = "A bandeira deve ter no máximo 30 caracteres.")
        String bandeira,

        @NotBlank(message = "Informe os 4 últimos dígitos do cartão.")
        @Pattern(regexp = "\\d{4}", message = "Informe exatamente os 4 últimos dígitos.")
        String ultimosQuatro,

        @NotNull(message = "O mês de validade é obrigatório.")
        @Min(value = 1, message = "O mês deve estar entre 1 e 12.")
        @Max(value = 12, message = "O mês deve estar entre 1 e 12.")
        Integer validadeMes,

        @NotNull(message = "O ano de validade é obrigatório.")
        @Min(value = 2000, message = "Ano de validade inválido.")
        @Max(value = 2100, message = "Ano de validade inválido.")
        Integer validadeAno) {
}
