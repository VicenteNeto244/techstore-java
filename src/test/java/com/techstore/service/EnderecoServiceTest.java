package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.EnderecoRequest;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.Usuario;
import com.techstore.repository.EnderecoEntregaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private EnderecoEntregaRepository repository;

    @InjectMocks
    private EnderecoService service;

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    @Test
    void naoAtualizaEnderecoQueNaoPertenceAoUsuario() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        // O repositório busca por id E dono: endereço de outra pessoa volta vazio.
        when(repository.findByIdAndUsuarioId(99L, 1L)).thenReturn(Optional.empty());

        EnderecoRequest request = new EnderecoRequest(
                "60000-000", "Fortaleza", "Rua A", "10", null, "Centro", "CE");

        assertThrows(RecursoNaoEncontradoException.class, () -> service.atualizar(EMAIL, 99L, request));
        verify(repository, never()).save(any(EnderecoEntrega.class));
    }

    @Test
    void naoExcluiEnderecoQueNaoPertenceAoUsuario() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(repository.findByIdAndUsuarioId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.excluir(EMAIL, 99L));
        verify(repository, never()).delete(any(EnderecoEntrega.class));
    }
}
