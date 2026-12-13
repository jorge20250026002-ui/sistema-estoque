package com.estoque.dto;

import java.math.BigDecimal;

public record DashboardResponse(
        long totalProdutos,
        long totalItens,
        BigDecimal valorTotal,
        long estoqueBaixo
) {
}