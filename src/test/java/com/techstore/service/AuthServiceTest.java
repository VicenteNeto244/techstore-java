package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.LoginRequest;
import com.techstore.dto.RegistroRequest;
import com.techstore.dto.TokenResponse;
import com.techstore.dto.UsuarioResponse;
import com.techstore.exception.EmailJaCadastradoException;
import com.techstore.model.Papel;
import com.techstore.model.Usuario;
import com.techstore.repository.UsuarioRepository;
import com.techstore.security.JwtService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;

    private RegistroRequest registro(String email) {
        return new RegistroRequest("Maria", email, "senha1234", "123.456.789-09",
                LocalDate.of(1995, 5, 20), "85999999999", null);
    }

    @Test
    void registraUsuarioComoUserComSenhaCriptografada() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senha1234")).thenReturn("HASH");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacao -> {
            Usuario salvo = invocacao.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        UsuarioResponse resposta = service.registrar(registro("  Maria@Email.com "));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("HASH", captor.getValue().getSenha());
        assertEquals(Papel.USER, captor.getValue().getPapel());
        assertEquals("maria@email.com", resposta.email());
        assertEquals(Papel.USER, resposta.papel());
    }

    @Test
    void naoRegistraQuandoEmailJaExiste() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThrows(EmailJaCadastradoException.class, () -> service.registrar(registro("maria@email.com")));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void loginComCredenciaisCorretasDevolveToken() {
        Usuario usuario = new Usuario();
        usuario.setEmail("maria@email.com");
        usuario.setPapel(Papel.USER);

        when(usuarioRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(usuario));
        when(jwtService.gerarToken(usuario)).thenReturn("token-falso");
        when(jwtService.getExpiracaoSegundos()).thenReturn(7200L);

        TokenResponse resposta = service.login(new LoginRequest("maria@email.com", "senha1234"));

        assertEquals("token-falso", resposta.token());
        assertEquals("Bearer", resposta.tipo());
        assertEquals(7200L, resposta.expiraEmSegundos());
        verify(authenticationManager).authenticate(any(Authentication.class));
    }

    @Test
    void loginComSenhaErradaNaoGeraToken() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("inválido"));

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("maria@email.com", "errada")));
        verify(jwtService, never()).gerarToken(any(Usuario.class));
    }
}
