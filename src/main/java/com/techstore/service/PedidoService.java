package com.techstore.service;

import com.techstore.dto.PedidoItemResponse;
import com.techstore.dto.PedidoRequest;
import com.techstore.dto.PedidoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.exception.RegraDeNegocioException;
import com.techstore.model.CarrinhoItem;
import com.techstore.model.EnderecoEntrega;
import com.techstore.model.FormaPagamento;
import com.techstore.model.ItemPedido;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final UsuarioLogado usuarioLogado;
    private final CarrinhoItemRepository carrinhoItemRepository;
    private final ProdutoRepository produtoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;
    private final EnderecoEntregaRepository enderecoEntregaRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional(rollbackFor = Exception.class)
    public PedidoResponse criar(String email, PedidoRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);
        FormaPagamento formaPagamento = formaPagamentoRepository.findById(request.formaPagamentoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Forma de pagamento %d não encontrada.".formatted(request.formaPagamentoId())));
        EnderecoEntrega endereco = enderecoEntregaRepository
                .findByIdAndUsuarioId(request.enderecoEntregaId(), usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Endereço %d não encontrado.".formatted(request.enderecoEntregaId())));
        List<CarrinhoItem> carrinho = carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(usuario.getId());
        if (carrinho.isEmpty()) {
            throw new RegraDeNegocioException("O carrinho está vazio.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFormaPagamento(formaPagamento);
        pedido.setEnderecoEntrega(endereco);
        BigDecimal total = BigDecimal.ZERO;

        for (CarrinhoItem carrinhoItem : carrinho) {
            Produto produto = carrinhoItem.getProduto();
            int quantidade = carrinhoItem.getQuantidade();
            int atualizados = produtoRepository.deduzirEstoqueSeDisponivel(produto.getId(), quantidade);
            if (atualizados == 0) {
                int disponivel = produtoRepository.buscarEstoqueAtual(produto.getId()).orElse(0);
                throw new RegraDeNegocioException(
                        "Estoque insuficiente. Disponível: %d.".formatted(disponivel));
            }

            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(quantidade));
            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(quantidade);
            item.setPrecoUnitario(precoUnitario);
            pedido.adicionarItem(item);
            total = total.add(subtotal);
        }

        pedido.setValorTotal(total);
        Pedido salvo = pedidoRepository.saveAndFlush(pedido);
        carrinhoItemRepository.deleteByUsuarioId(usuario.getId());
        return paraResponse(salvo);
    }

    private PedidoResponse paraResponse(Pedido pedido) {
        List<PedidoItemResponse> itens = pedido.getItens().stream()
                .map(item -> {
                    BigDecimal subtotal = item.getPrecoUnitario()
                            .multiply(BigDecimal.valueOf(item.getQuantidade()));
                    return new PedidoItemResponse(
                            item.getProduto().getId(),
                            item.getProduto().getNome(),
                            item.getQuantidade(),
                            item.getPrecoUnitario(),
                            subtotal);
                })
                .toList();
        return new PedidoResponse(
                pedido.getId(), pedido.getStatus(), pedido.getValorTotal(), pedido.getCriadoEm(), itens);
    }
}
