package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.Favorito;
import com.techstore.model.Produto;
import com.techstore.model.Usuario;
import com.techstore.repository.FavoritoRepository;
import com.techstore.repository.ProdutoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FavoritoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private FavoritoRepository favoritoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private FavoritoService service;

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    @Test
    void favoritarDuasVezesNaoCriaDuplicata() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(new Produto()));
        when(favoritoRepository.existsByUsuarioIdAndProdutoId(1L, 10L)).thenReturn(true);

        service.adicionar(EMAIL, 10L);

        verify(favoritoRepository, never()).save(any(Favorito.class));
    }

    @Test
    void favoritaProdutoNovo() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(new Produto()));
        when(favoritoRepository.existsByUsuarioIdAndProdutoId(1L, 10L)).thenReturn(false);

        service.adicionar(EMAIL, 10L);

        verify(favoritoRepository).save(any(Favorito.class));
    }

    @Test
    void naoFavoritaProdutoInexistente() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.adicionar(EMAIL, 99L));
        verify(favoritoRepository, never()).save(any(Favorito.class));
    }
}
