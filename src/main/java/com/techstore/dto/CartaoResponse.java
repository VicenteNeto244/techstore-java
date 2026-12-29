package com.techstore.dto;

public record CartaoResponse(
        Long id,
        String nomeTitular,
        String bandeira,
        String ultimosQuatro,
        Integer validadeMes,
        Integer validadeAno) {
}
