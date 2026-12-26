package com.techstore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @NotNull(message = "O preço é obrigatório.")
        @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O preço aceita até 8 dígitos inteiros e 2 casas decimais.")
        BigDecimal preco,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String descricao,

        @Size(max = 50, message = "O tamanho deve ter no máximo 50 caracteres.")
        String tamanho,

        @Size(max = 50, message = "A cor deve ter no máximo 50 caracteres.")
        String cor,

        @Size(max = 50, message = "O código de barras deve ter no máximo 50 caracteres.")
        String codigoBarras,

        @Size(max = 255, message = "A URL da imagem deve ter no máximo 255 caracteres.")
        String imagemUrl,

        @NotNull(message = "A quantidade em estoque é obrigatória.")
        @Min(value = 0, message = "O estoque não pode ser negativo.")
        Integer quantidadeEstoque,

        @NotNull(message = "A categoria é obrigatória.")
        Long categoriaId,

        @NotNull(message = "A subcategoria é obrigatória.")
        Long subCategoriaId) {
}
