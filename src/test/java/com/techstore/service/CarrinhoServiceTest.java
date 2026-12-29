package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.CarrinhoItemRequest;
import com.techstore.dto.CarrinhoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CarrinhoItem;
import com.techstore.model.Produto;
import com.techstore.model.Usuario;
import com.techstore.repository.CarrinhoItemRepository;
import com.techstore.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CarrinhoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private CarrinhoItemRepository carrinhoItemRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private CarrinhoService service;

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    private Produto produto(Long id, String preco, int estoque) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome("Produto " + id);
        produto.setPreco(new BigDecimal(preco));
        produto.setQuantidadeEstoque(estoque);
        return produto;
    }

    private CarrinhoItem item(Produto produto, int quantidade) {
        CarrinhoItem item = new CarrinhoItem();
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        return item;
    }

    @Test
    void rejeitaQuantidadeMaiorQueOEstoque() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto(10L, "10.50", 3)));

        assertThrows(RegraDeNegocioException.class,
                () -> service.definirQuantidade(EMAIL, 10L, new CarrinhoItemRequest(5)));
        verify(carrinhoItemRepository, never()).save(any(CarrinhoItem.class));
    }

    @Test
    void rejeitaProdutoInexistente() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.definirQuantidade(EMAIL, 99L, new CarrinhoItemRequest(1)));
    }

    @Test
    void criaItemNovoQuandoOProdutoAindaNaoEstaNoCarrinho() {
        Produto produto = produto(10L, "10.50", 10);
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(produtoRepository.findById(10L)).thenReturn(Optional.of(produto));
        when(carrinhoItemRepository.findByUsuarioIdAndProdutoId(1L, 10L)).thenReturn(Optional.empty());
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L)).thenReturn(List.of(item(produto, 2)));

        CarrinhoResponse resposta = service.definirQuantidade(EMAIL, 10L, new CarrinhoItemRequest(2));

        ArgumentCaptor<CarrinhoItem> captor = ArgumentCaptor.forClass(CarrinhoItem.class);
        verify(carrinhoItemRepository).save(captor.capture());
        assertEquals(2, captor.getValue().getQuantidade());
        assertEquals(10L, captor.getValue().getProduto().getId());
        assertEquals(0, new BigDecimal("21.00").compareTo(resposta.total()));
    }

    @Test
    void calculaSubtotaisETotalNoServidor() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L)).thenReturn(List.of(
                item(produto(1L, "10.50", 10), 2),
                item(produto(2L, "5.00", 10), 3)));

        CarrinhoResponse resposta = service.listar(EMAIL);

        assertEquals(2, resposta.itens().size());
        assertEquals(0, new BigDecimal("21.00").compareTo(resposta.itens().get(0).subtotal()));
        assertEquals(0, new BigDecimal("15.00").compareTo(resposta.itens().get(1).subtotal()));
        assertEquals(0, new BigDecimal("36.00").compareTo(resposta.total()));
    }
}
