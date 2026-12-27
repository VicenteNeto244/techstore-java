package com.techstore.dto;

/** Resposta do login. O cliente envia o token no cabeçalho: Authorization: Bearer {token}. */
public record TokenResponse(String token, String tipo, long expiraEmSegundos) {
}
