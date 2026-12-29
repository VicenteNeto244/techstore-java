package com.techstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techstore.dto.PedidoRequest;
import com.techstore.dto.PedidoResponse;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CarrinhoItem;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.FormaPagamento;
import com.techstore.model.Pedido;
import com.techstore.model.Produto;
import com.techstore.model.Usuario;
import com.techstore.repository.CarrinhoItemRepository;
import com.techstore.repository.EnderecoEntregaRepository;
import com.techstore.repository.FormaPagamentoRepository;
import com.techstore.repository.PedidoRepository;
import com.techstore.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final String EMAIL = "maria@email.com";

    @Mock
    private UsuarioLogado usuarioLogado;

    @Mock
    private CarrinhoItemRepository carrinhoItemRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private FormaPagamentoRepository formaPagamentoRepository;

    @Mock
    private EnderecoEntregaRepository enderecoEntregaRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService service;

    private Usuario usuario;
    private FormaPagamento formaPagamento;
    private EnderecoEntrega endereco;

    @BeforeEach
    void configurarDadosDeCheckout() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail(EMAIL);
        formaPagamento = new FormaPagamento();
        formaPagamento.setId(5L);
        endereco = new EnderecoEntrega();
        endereco.setId(7L);

        when(usuarioLogado.buscar(EMAIL)).thenReturn(usuario);
        when(formaPagamentoRepository.findById(5L)).thenReturn(Optional.of(formaPagamento));
        when(enderecoEntregaRepository.findByIdAndUsuarioId(7L, 1L)).thenReturn(Optional.of(endereco));
    }

    @Test
    void calculaTotalEPrecosDosItensComValoresDoProdutoESubtraiEstoque() {
        Produto primeiro = produto(10L, "10.50");
        Produto segundo = produto(20L, "5.00");
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L)).thenReturn(List.of(
                item(primeiro, 2), item(segundo, 3)));
        when(produtoRepository.deduzirEstoqueSeDisponivel(10L, 2)).thenReturn(1);
        when(produtoRepository.deduzirEstoqueSeDisponivel(20L, 3)).thenReturn(1);
        when(pedidoRepository.saveAndFlush(any(Pedido.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoResponse resposta = service.criar(EMAIL, new PedidoRequest(5L, 7L));

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).saveAndFlush(captor.capture());
        Pedido pedidoSalvo = captor.getValue();
        assertEquals(0, new BigDecimal("36.00").compareTo(pedidoSalvo.getValorTotal()));
        assertEquals(2, pedidoSalvo.getItens().size());
        assertEquals(0, new BigDecimal("10.50")
                .compareTo(pedidoSalvo.getItens().get(0).getPrecoUnitario()));
        assertEquals(0, new BigDecimal("5.00")
                .compareTo(pedidoSalvo.getItens().get(1).getPrecoUnitario()));
        assertEquals(0, new BigDecimal("36.00").compareTo(resposta.valorTotal()));
        verify(produtoRepository).deduzirEstoqueSeDisponivel(10L, 2);
        verify(produtoRepository).deduzirEstoqueSeDisponivel(20L, 3);
        verify(carrinhoItemRepository).deleteByUsuarioId(1L);
    }

    @Test
    void estoqueInsuficienteNaoSalvaPedidoNemLimpaCarrinho() {
        Produto produto = produto(10L, "10.50");
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L))
                .thenReturn(List.of(item(produto, 4)));
        when(produtoRepository.deduzirEstoqueSeDisponivel(10L, 4)).thenReturn(0);
        when(produtoRepository.buscarEstoqueAtual(10L)).thenReturn(Optional.of(2));

        RegraDeNegocioException erro = assertThrows(RegraDeNegocioException.class,
                () -> service.criar(EMAIL, new PedidoRequest(5L, 7L)));

        assertEquals("Estoque insuficiente. Disponível: 2.", erro.getMessage());
        verify(pedidoRepository, never()).saveAndFlush(any(Pedido.class));
        verify(carrinhoItemRepository, never()).deleteByUsuarioId(1L);
    }

    @Test
    void falhaAoPersistirPedidoPropagaErroSemLimparCarrinhoEServicoETransacional() throws NoSuchMethodException {
        Produto produto = produto(10L, "10.50");
        when(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(1L))
                .thenReturn(List.of(item(produto, 1)));
        when(produtoRepository.deduzirEstoqueSeDisponivel(10L, 1)).thenReturn(1);
        when(pedidoRepository.saveAndFlush(any(Pedido.class)))
                .thenThrow(new IllegalStateException("Falha simulada ao persistir pedido"));

        assertThrows(IllegalStateException.class,
                () -> service.criar(EMAIL, new PedidoRequest(5L, 7L)));

        verify(produtoRepository).deduzirEstoqueSeDisponivel(10L, 1);
        verify(carrinhoItemRepository, never()).deleteByUsuarioId(1L);
        Transactional transacional = PedidoService.class
                .getMethod("criar", String.class, PedidoRequest.class)
                .getAnnotation(Transactional.class);
        assertArrayEquals(new Class<?>[] {Exception.class}, transacional.rollbackFor());
    }

    private Produto produto(Long id, String preco) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome("Produto " + id);
        produto.setPreco(new BigDecimal(preco));
        return produto;
    }

    private CarrinhoItem item(Produto produto, int quantidade) {
        CarrinhoItem item = new CarrinhoItem();
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        return item;
    }
}
