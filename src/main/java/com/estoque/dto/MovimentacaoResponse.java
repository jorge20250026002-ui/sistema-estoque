package com.estoque.dto;

import com.estoque.model.TipoMovimentacao;

import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        Long produtoId,
        String produtoNome,
        TipoMovimentacao tipo,
        int quantidade,
        LocalDateTime dataHora,
        String usuario
) {
}