package com.estoque.dto;

import com.estoque.model.TipoMovimentacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MovimentacaoRequest(
        @NotNull(message = "Selecione um produto") Long produtoId,
        @NotNull(message = "Informe o tipo da movimentação") TipoMovimentacao tipo,
        @Min(value = 1, message = "A quantidade deve ser pelo menos 1") int quantidade
) {
}