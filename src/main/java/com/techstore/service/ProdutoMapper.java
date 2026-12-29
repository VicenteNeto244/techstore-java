package com.techstore.service;

import com.techstore.dto.ProdutoResponse;
import com.techstore.model.Produto;

/** Converte Produto em ProdutoResponse. Usado pelo catálogo e pelos favoritos. */
public final class ProdutoMapper {

    private ProdutoMapper() {
    }

    public static ProdutoResponse paraResponse(Produto produto) {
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
