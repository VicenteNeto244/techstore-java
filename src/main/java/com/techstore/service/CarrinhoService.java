package com.techstore.service;

import com.techstore.dto.CarrinhoItemRequest;
import com.techstore.dto.CarrinhoItemResponse;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarrinhoService {

    private final UsuarioLogado usuarioLogado;
    private final CarrinhoItemRepository carrinhoItemRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public CarrinhoResponse listar(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        return montar(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(usuario.getId()));
    }

    /** Define a quantidade de um produto no carrinho: cria o item se não existir, ou atualiza. */
    @Transactional
    public CarrinhoResponse definirQuantidade(String email, Long produtoId, CarrinhoItemRequest request) {
        Usuario usuario = usuarioLogado.buscar(email);
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto %d não encontrado.".formatted(produtoId)));

        if (request.quantidade() > produto.getQuantidadeEstoque()) {
            throw new RegraDeNegocioException(
                    "Estoque insuficiente. Disponível: %d.".formatted(produto.getQuantidadeEstoque()));
        }

        CarrinhoItem item = carrinhoItemRepository.findByUsuarioIdAndProdutoId(usuario.getId(), produtoId)
                .orElseGet(() -> {
                    CarrinhoItem novo = new CarrinhoItem();
                    novo.setUsuario(usuario);
                    novo.setProduto(produto);
                    return novo;
                });
        item.setQuantidade(request.quantidade());
        carrinhoItemRepository.save(item);

        return montar(carrinhoItemRepository.findByUsuarioIdOrderByIdAsc(usuario.getId()));
    }

    @Transactional
    public void remover(String email, Long produtoId) {
        Usuario usuario = usuarioLogado.buscar(email);
        carrinhoItemRepository.findByUsuarioIdAndProdutoId(usuario.getId(), produtoId)
                .ifPresent(carrinhoItemRepository::delete);
    }

    @Transactional
    public void limpar(String email) {
        Usuario usuario = usuarioLogado.buscar(email);
        carrinhoItemRepository.deleteByUsuarioId(usuario.getId());
    }

    // Subtotais e total são calculados aqui, no servidor, a partir do preço atual do produto.
    private CarrinhoResponse montar(List<CarrinhoItem> itens) {
        List<CarrinhoItemResponse> respostas = itens.stream()
                .map(item -> {
                    Produto produto = item.getProduto();
                    BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade()));
                    return new CarrinhoItemResponse(
                            produto.getId(), produto.getNome(), produto.getPreco(), item.getQuantidade(), subtotal);
                })
                .toList();

        BigDecimal total = respostas.stream()
                .map(CarrinhoItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CarrinhoResponse(respostas, total);
    }
}
