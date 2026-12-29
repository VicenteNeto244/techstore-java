package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.CartaoRequest;
import com.techstore.dto.CartaoResponse;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CartaoSalvo;
import com.techstore.model.Usuario;
import com.techstore.repository.CartaoSalvoRepository;
import java.time.Year;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartaoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private CartaoSalvoRepository repository;

    @InjectMocks
    private CartaoService service;

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    @Test
    void rejeitaCartaoVencido() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());

        CartaoRequest vencido = new CartaoRequest("Maria Silva", "Visa", "1234", 1, 2020);

        assertThrows(RegraDeNegocioException.class, () -> service.criar(EMAIL, vencido));
        verify(repository, never()).save(any(CartaoSalvo.class));
    }

    @Test
    void salvaCartaoValidoApenasComOsUltimosQuatroDigitos() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(repository.save(any(CartaoSalvo.class))).thenAnswer(invocacao -> {
            CartaoSalvo salvo = invocacao.getArgument(0);
            salvo.setId(7L);
            return salvo;
        });

        int anoFuturo = Year.now().getValue() + 2;
        CartaoResponse resposta = service.criar(EMAIL, new CartaoRequest("Maria Silva", "Visa", "1234", 12, anoFuturo));

        assertEquals(7L, resposta.id());
        assertEquals("1234", resposta.ultimosQuatro());
        assertEquals("Visa", resposta.bandeira());
        assertEquals(anoFuturo, resposta.validadeAno());
    }
}
