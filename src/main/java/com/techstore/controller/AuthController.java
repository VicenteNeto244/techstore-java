package com.techstore.controller;

import com.techstore.dto.LoginRequest;
import com.techstore.dto.RegistroRequest;
import com.techstore.dto.TokenResponse;
import com.techstore.dto.UsuarioResponse;
import com.techstore.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Devolve o usuário dono do token enviado. Útil para testar se o token está funcionando. */
    @GetMapping("/eu")
    public UsuarioResponse eu(Authentication autenticacao) {
        return authService.perfil(autenticacao.getName());
    }
}
