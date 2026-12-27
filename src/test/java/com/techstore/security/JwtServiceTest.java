package com.techstore.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import io.jsonwebtoken.Claims;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-mais-de-trinta-e-dois-caracteres";
    private static final String OUTRO_SEGREDO = "outro-segredo-de-teste-tambem-com-mais-de-32-caracteres";

    private Usuario usuario(Papel papel) {
        Usuario usuario = new Usuario();
        usuario.setEmail("admin@techstore.com");
        usuario.setPapel(papel);
        return usuario;
    }

    @Test
    void geraTokenValidoComEmailEPapel() {
        JwtService jwtService = new JwtService(SEGREDO, 60);

        String token = jwtService.gerarToken(usuario(Papel.ADMIN));
        Optional<Claims> claims = jwtService.validar(token);

        assertTrue(claims.isPresent());
        assertEquals("admin@techstore.com", claims.get().getSubject());
        assertEquals("ADMIN", claims.get().get("papel", String.class));
    }

    @Test
    void rejeitaTokenAssinadoComOutraChave() {
        JwtService emissor = new JwtService(OUTRO_SEGREDO, 60);
        JwtService validador = new JwtService(SEGREDO, 60);

        String tokenFalso = emissor.gerarToken(usuario(Papel.ADMIN));

        assertTrue(validador.validar(tokenFalso).isEmpty());
    }

    @Test
    void rejeitaTokenExpirado() {
        JwtService jwtService = new JwtService(SEGREDO, -1);

        String token = jwtService.gerarToken(usuario(Papel.USER));

        assertTrue(jwtService.validar(token).isEmpty());
    }

    @Test
    void rejeitaTextoQueNaoEhToken() {
        JwtService jwtService = new JwtService(SEGREDO, 60);

        assertTrue(jwtService.validar("isto-nao-e-um-token").isEmpty());
    }

    @Test
    void recusaSegredoCurtoDemais() {
        assertThrows(IllegalStateException.class, () -> new JwtService("curto", 60));
    }
}
