package com.techstore.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        String descricao,
        String tamanho,
        String cor,
        String codigoBarras,
        String imagemUrl,
        Integer quantidadeEstoque,
        Long categoriaId,
        String categoriaNome,
        Long subCategoriaId,
        String subCategoriaNome) {
}
