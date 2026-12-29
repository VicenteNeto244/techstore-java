package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.FinalizarPedidoRequest;
import com.techstore.dto.PedidoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CarrinhoItem;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.FormaPagamento;
import com.techstore.model.ItemPedido;
import com.techstore.model.Pedido;
import com.techstore.model.Produto;
import com.techstore.model.StatusPedido;
import com.techstore.model.Usuario;
import com.techstore.repository.CarrinhoItemRepository;
import com.techstore.repository.EnderecoEntregaRepository;
import com.techstore.repository.FormaPagamentoRepository;
import com.techstore.repository.PedidoRepository;
import com.techstore.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private CarrinhoItemRepository carrinhoItemRepository;

    @Mock
    private EnderecoEntregaRepository enderecoRepository;

    @Mock
    private FormaPagamentoRepository formaPagamentoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PedidoService service;

    // ----- Montagem de dados de teste -----

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    private EnderecoEntrega endereco() {
        EnderecoEntrega endereco = new EnderecoEntrega();
        endereco.setId(5L);
        endereco.setCep("60000-000");
        endereco.setCidade("Fortaleza");
        endereco.setRua("Rua A");
        endereco.setNumero("10");
        return endereco;
    }

    private FormaPagamento formaPagamento() {
        FormaPagamento forma = new FormaPagamento();
        forma.setId(2L);
        forma.setNome("Pix");
        return forma;
    }

    private Produto produto(Long id, String preco) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome("Produto " + id);
        produto.setPreco(new BigDecimal(preco));
        return produto;
    }

    private CarrinhoItem itemCarrinho(Produto produto, int quantidade) {
        CarrinhoItem item = new CarrinhoItem();
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        return item;
    }

    private Pedido pedido(StatusPedido status) {
        Pedido pedido = new Pedido();
        pedido.setId(100L);
        pedido.setUsuario(usuario());
        pedido.setFormaPagamento(formaPagamento());
        pedido.setEnderecoEntrega(endereco());
        pedido.setStatus(status);
        pedido.setValorTotal(new BigDecimal("21.00"));

        ItemPedido item = new ItemPedido();
        item.setProduto(produto(1L, "10.50"));
        item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("10.50"));
        pedido.adicionarItem(item);
        return pedido;
    }

    // ----- Finalizar pedido -----

    @Test
    void finalizaPedidoCalculandoTotalNoServidorEBaixandoEstoque() {
        Produto p1 = produto(1L, "10.50");
        Produto p2 = produto(2L, "5.00");

        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        // Carrinho propositalmente fora de ordem: o service deve ordenar por id do produto.
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L))
                .thenReturn(List.of(itemCarrinho(p2, 3), itemCarrinho(p1, 2)));
        when(enderecoRepository.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(endereco()));
        when(formaPagamentoRepository.findById(2L)).thenReturn(Optional.of(formaPagamento()));
        when(produtoRepository.baixarEstoque(1L, 2)).thenReturn(1);
        when(produtoRepository.baixarEstoque(2L, 3)).thenReturn(1);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> {
            Pedido salvo = invocacao.getArgument(0);
            salvo.setId(100L);
            return salvo;
        });

        PedidoResponse resposta = service.finalizar(EMAIL, new FinalizarPedidoRequest(2L, 5L));

        assertEquals(100L, resposta.id());
        assertEquals(StatusPedido.PENDENTE, resposta.status());
        assertEquals(0, new BigDecimal("36.00").compareTo(resposta.valorTotal()));
        assertEquals(2, resposta.itens().size());
        assertEquals(1L, resposta.itens().get(0).produtoId());
        assertEquals(0, new BigDecimal("10.50").compareTo(resposta.itens().get(0).precoUnitario()));
        verify(carrinhoItemRepository).deleteByUsuarioId(1L);
    }

    @Test
    void naoFinalizaComCarrinhoVazio() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L)).thenReturn(new ArrayList<>());

        assertThrows(RegraDeNegocioException.class,
                () -> service.finalizar(EMAIL, new FinalizarPedidoRequest(2L, 5L)));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void naoFinalizaQuandoOEstoqueNaoBasta() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L))
                .thenReturn(List.of(itemCarrinho(produto(1L, "10.50"), 2)));
        when(enderecoRepository.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(endereco()));
        when(formaPagamentoRepository.findById(2L)).thenReturn(Optional.of(formaPagamento()));
        when(produtoRepository.baixarEstoque(1L, 2)).thenReturn(0); // 0 linhas alteradas = sem estoque

        assertThrows(RegraDeNegocioException.class,
                () -> service.finalizar(EMAIL, new FinalizarPedidoRequest(2L, 5L)));
        verify(pedidoRepository, never()).save(any(Pedido.class));
        verify(carrinhoItemRepository, never()).deleteByUsuarioId(anyLong());
    }

    @Test
    void naoFinalizaComEnderecoDeOutroUsuario() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L))
                .thenReturn(List.of(itemCarrinho(produto(1L, "10.50"), 2)));
        when(enderecoRepository.findByIdAndUsuarioId(77L, 1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.finalizar(EMAIL, new FinalizarPedidoRequest(2L, 77L)));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    // ----- Cancelamento pelo cliente -----

    @Test
    void cancelaPedidoPendenteEDevolveOEstoque() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(pedidoRepository.findByIdAndUsuarioId(100L, 1L)).thenReturn(Optional.of(pedido(StatusPedido.PENDENTE)));

        PedidoResponse resposta = service.cancelar(EMAIL, 100L);

        assertEquals(StatusPedido.CANCELADO, resposta.status());
        verify(produtoRepository).reporEstoque(1L, 2);
    }

    @Test
    void clienteNaoCancelaPedidoJaPago() {
        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario());
        when(pedidoRepository.findByIdAndUsuarioId(100L, 1L)).thenReturn(Optional.of(pedido(StatusPedido.PAGO)));

        assertThrows(RegraDeNegocioException.class, () -> service.cancelar(EMAIL, 100L));
        verify(produtoRepository, never()).reporEstoque(anyLong(), anyInt());
    }

    // ----- Administração -----

    @Test
    void adminAvancaOStatusDePendenteParaPago() {
        when(pedidoRepository.findById(100L)).thenReturn(Optional.of(pedido(StatusPedido.PENDENTE)));

        PedidoResponse resposta = service.atualizarStatus(100L, StatusPedido.PAGO);

        assertEquals(StatusPedido.PAGO, resposta.status());
    }

    @Test
    void adminNaoVoltaUmPedidoEntregue() {
        when(pedidoRepository.findById(100L)).thenReturn(Optional.of(pedido(StatusPedido.ENTREGUE)));

        assertThrows(RegraDeNegocioException.class, () -> service.atualizarStatus(100L, StatusPedido.PAGO));
    }

    @Test
    void adminCancelaPedidoPagoEDevolveOEstoque() {
        when(pedidoRepository.findById(100L)).thenReturn(Optional.of(pedido(StatusPedido.PAGO)));

        PedidoResponse resposta = service.atualizarStatus(100L, StatusPedido.CANCELADO);

        assertEquals(StatusPedido.CANCELADO, resposta.status());
        verify(produtoRepository).reporEstoque(1L, 2);
    }
}
