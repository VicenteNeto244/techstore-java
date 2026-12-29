package com.techstore.dto;

public record EnderecoResponse(
        Long id,
        String cep,
        String cidade,
        String rua,
        String numero,
        String complemento,
        String bairro,
        String estado) {
}
