package com.techstore.service;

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
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    // Quais mudanças de status são permitidas. Estados finais (ENTREGUE e CANCELADO) não mudam mais.
    private static final Map<StatusPedido, Set<StatusPedido>> TRANSICOES = Map.of(
            StatusPedido.PENDENTE, Set.of(StatusPedido.PAGO, StatusPedido.CANCELADO),
            StatusPedido.PAGO, Set.of(StatusPedido.ENVIADO, StatusPedido.CANCELADO),
            StatusPedido.ENVIADO, Set.of(StatusPedido.ENTREGUE),
            StatusPedido.ENTREGUE, Set.of(),
            StatusPedido.CANCELADO, Set.of());

    private final UsuarioLogado usuarioLogado;
    private final PedidoRepository pedidoRepository;
    private final CarrinhoItemRepository carrinhoItemRepository;
    private final EnderecoEntregaRepository enderecoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;
    private final ProdutoRepository produtoRepository;

    /**
     * Transforma o carrinho em pedido. Tudo acontece em UMA transação: se qualquer passo falhar
     * (por exemplo, falta de estoque em um item), nada é gravado e o carrinho continua como estava.
     */
    @Transactional
    public PedidoResponse finalizar(String email, FinalizarPedidoRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);

        List<CarrinhoItem> itensCarrinho = new ArrayList<>(
                carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(usuario.getId()));
        if (itensCarrinho.isEmpty()) {
            throw new RegraDeNegocioException("O carrinho está vazio.");
        }

        EnderecoEntrega endereco = enderecoRepository
                .findByIdAndUsuarioId(request.enderecoEntregaId(), usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Endereço %d não encontrado.".formatted(request.enderecoEntregaId())));

        FormaPagamento formaPagamento = formaPagamentoRepository.findById(request.formaPagamentoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Forma de pagamento %d não encontrada.".formatted(request.formaPagamentoId())));

        // Ordem fixa de produtos: dois pedidos simultâneos nunca travam um ao outro (deadlock).
        itensCarrinho.sort(Comparator.comparing((CarrinhoItem item) -> item.getProduto().getId()));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFormaPagamento(formaPagamento);
        pedido.setEnderecoEntrega(endereco);

        BigDecimal total = BigDecimal.ZERO;
        for (CarrinhoItem itemCarrinho : itensCarrinho) {
            Produto produto = itemCarrinho.getProduto();
            int quantidade = itemCarrinho.getQuantidade();

            // Baixa atômica: devolve 0 se, nesse instante, o estoque já não for suficiente.
            if (produtoRepository.baixarEstoque(produto.getId(), quantidade) == 0) {
                throw new RegraDeNegocioException(
                        "Estoque insuficiente para \"%s\".".formatted(produto.getNome()));
            }

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(quantidade);
            item.setPrecoUnitario(produto.getPreco()); // preço congelado no momento da compra
            pedido.adicionarItem(item);

            total = total.add(produto.getPreco().multiply(BigDecimal.valueOf(quantidade)));
        }

        // O total é calculado aqui, no servidor. Nada que o cliente envie altera o valor.
        pedido.setValorTotal(total);
        Pedido salvo = pedidoRepository.save(pedido);

        carrinhoItemRepository.deleteByUsuarioId(usuario.getId());

        return PedidoMapper.paraResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarDoUsuario(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        return pedidoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuario.getId()).stream()
                .map(PedidoMapper::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarDoUsuario(String email, Long id) {
        Usuario usuario = usuarioLogado.buscar(email);
        return PedidoMapper.paraResponse(buscarPedidoDoUsuario(id, usuario));
    }

    @Transactional
    public PedidoResponse cancelar(String email, Long id) {
        Usuario usuario = usuarioLogado.buscar(email);
        Pedido pedido = buscarPedidoDoUsuario(id, usuario);

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraDeNegocioException("Só é possível cancelar pedidos pendentes.");
        }

        cancelarERepor(pedido);
        return PedidoMapper.paraResponse(pedido);
    }

    // ----- Administração -----

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos(StatusPedido status) {
        List<Pedido> pedidos = status == null
                ? pedidoRepository.findAllByOrderByCriadoEmDesc()
                : pedidoRepository.findByStatusOrderByCriadoEmDesc(status);
        return pedidos.stream().map(PedidoMapper::paraResponse).toList();
    }

    @Transactional
    public PedidoResponse atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido %d não encontrado.".formatted(id)));

        if (!TRANSICOES.get(pedido.getStatus()).contains(novoStatus)) {
            throw new RegraDeNegocioException(
                    "Mudança de status inválida: de %s para %s.".formatted(pedido.getStatus(), novoStatus));
        }

        if (novoStatus == StatusPedido.CANCELADO) {
            cancelarERepor(pedido);
        } else {
            pedido.setStatus(novoStatus);
        }
        return PedidoMapper.paraResponse(pedido);
    }

    // ----- Internos -----

    private Pedido buscarPedidoDoUsuario(Long id, Usuario usuario) {
        // Pedido de outra pessoa recebe o mesmo 404 de um id que não existe.
        return pedidoRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido %d não encontrado.".formatted(id)));
    }

    private void cancelarERepor(Pedido pedido) {
        pedido.setStatus(StatusPedido.CANCELADO);
        for (ItemPedido item : pedido.getItens()) {
            produtoRepository.reporEstoque(item.getProduto().getId(), item.getQuantidade());
        }
    }
}
