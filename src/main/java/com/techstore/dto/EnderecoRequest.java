package com.techstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoRequest(
        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP inválido. Use 00000-000 ou apenas os números.")
        String cep,

        @NotBlank(message = "A cidade é obrigatória.")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres.")
        String cidade,

        @NotBlank(message = "A rua é obrigatória.")
        @Size(max = 100, message = "A rua deve ter no máximo 100 caracteres.")
        String rua,

        @NotBlank(message = "O número é obrigatório.")
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
        String numero,

        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres.")
        String complemento,

        @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
        String bairro,

        @Size(max = 50, message = "O estado deve ter no máximo 50 caracteres.")
        String estado) {
}
