package com.techstore.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarrinhoResponse(List<CarrinhoItemResponse> itens, BigDecimal total) {
}
