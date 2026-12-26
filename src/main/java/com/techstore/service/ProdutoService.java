package com.techstore.service;

import com.techstore.dto.ProdutoRequest;
import com.techstore.dto.ProdutoResponse;
import com.techstore.exception.RecursoNaoEncontradoException;
import com.techstore.model.Categoria;
import com.techstore.model.Produto;
import com.techstore.model.SubCategoria;
import com.techstore.repository.CategoriaRepository;
import com.techstore.repository.ProdutoRepository;
import com.techstore.repository.SubCategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final SubCategoriaRepository subCategoriaRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(Long categoriaId) {
        List<Produto> produtos = categoriaId == null
                ? produtoRepository.findAll()
                : produtoRepository.findByCategoriaId(categoriaId);
        return produtos.stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = new Produto();
        preencher(produto, request);
        return paraResponse(produtoRepository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarEntidade(id);
        preencher(produto, request);
        return paraResponse(produtoRepository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarEntidade(id);
        produtoRepository.delete(produto);
        // Produto que já aparece em algum pedido não pode ser apagado: vira HTTP 409.
        produtoRepository.flush();
    }

    private void preencher(Produto produto, ProdutoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria %d não encontrada.".formatted(request.categoriaId())));
        SubCategoria subCategoria = subCategoriaRepository.findById(request.subCategoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Subcategoria %d não encontrada.".formatted(request.subCategoriaId())));

        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        produto.setDescricao(request.descricao());
        produto.setTamanho(request.tamanho());
        produto.setCor(request.cor());
        produto.setCodigoBarras(request.codigoBarras());
        produto.setImagemUrl(request.imagemUrl());
        produto.setQuantidadeEstoque(request.quantidadeEstoque());
        produto.setCategoria(categoria);
        produto.setSubCategoria(subCategoria);
    }

    private Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto %d não encontrado.".formatted(id)));
    }

    private ProdutoResponse paraResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getDescricao(),
                produto.getTamanho(),
                produto.getCor(),
                produto.getCodigoBarras(),
                produto.getImagemUrl(),
                produto.getQuantidadeEstoque(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome(),
                produto.getSubCategoria().getId(),
                produto.getSubCategoria().getNome());
    }
}
