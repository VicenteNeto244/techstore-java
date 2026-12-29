package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.AlterarSenhaRequest;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PerfilService service;

    private Usuario usuarioComSenha(String hash) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        usuario.setSenha(hash);
        return usuario;
    }

    @Test
    void naoTrocaASenhaQuandoASenhaAtualEstaErrada() {
        Usuario usuario = usuarioComSenha("HASH-ANTIGO");
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario);
        when(passwordEncoder.matches("errada", "HASH-ANTIGO")).thenReturn(false);

        assertThrows(RegraDeNegocioException.class,
                () -> service.alterarSenha(EMAIL, new AlterarSenhaRequest("errada", "novaSenha123")));

        assertEquals("HASH-ANTIGO", usuario.getSenha());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void trocaASenhaGuardandoOHashDaNova() {
        Usuario usuario = usuarioComSenha("HASH-ANTIGO");
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario);
        when(passwordEncoder.matches("senhaAtual1", "HASH-ANTIGO")).thenReturn(true);
        when(passwordEncoder.encode("novaSenha123")).thenReturn("HASH-NOVO");

        service.alterarSenha(EMAIL, new AlterarSenhaRequest("senhaAtual1", "novaSenha123"));

        assertEquals("HASH-NOVO", usuario.getSenha());
        verify(usuarioRepository).save(usuario);
    }
}
