package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.ProdutoRequest;
import com.techstore.dto.ProdutoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.Categoria;
import com.techstore.model.Produto;
import com.techstore.model.SubCategoria;
import com.techstore.repository.CategoriaRepository;
import com.techstore.repository.ProdutoRepository;
import com.techstore.repository.SubCategoriaRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Teste unitário: não sobe o Spring nem o banco. Os repositórios são "dublês" (mocks).
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private SubCategoriaRepository subCategoriaRepository;

    @InjectMocks
    private ProdutoService service;

    @Test
    void criaProdutoQuandoCategoriaESubcategoriaExistem() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Periféricos");

        SubCategoria subCategoria = new SubCategoria();
        subCategoria.setId(2L);
        subCategoria.setNome("Mouses");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(subCategoriaRepository.findById(2L)).thenReturn(Optional.of(subCategoria));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocacao -> {
            Produto salvo = invocacao.getArgument(0);
            salvo.setId(10L);
            return salvo;
        });

        ProdutoRequest request = new ProdutoRequest(
                "Mouse Gamer", new BigDecimal("129.90"), "RGB", null, null, null, null, 15, 1L, 2L);

        ProdutoResponse resposta = service.criar(request);

        assertEquals(10L, resposta.id());
        assertEquals("Mouse Gamer", resposta.nome());
        assertEquals(new BigDecimal("129.90"), resposta.preco());
        assertEquals(15, resposta.quantidadeEstoque());
        assertEquals("Periféricos", resposta.categoriaNome());
        assertEquals("Mouses", resposta.subCategoriaNome());
    }

    @Test
    void naoCriaProdutoQuandoCategoriaNaoExiste() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        ProdutoRequest request = new ProdutoRequest(
                "Mouse Gamer", new BigDecimal("129.90"), null, null, null, null, null, 15, 99L, 2L);

        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(request));
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void lancaErroAoBuscarProdutoInexistente() {
        when(produtoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscar(5L));
    }
}
