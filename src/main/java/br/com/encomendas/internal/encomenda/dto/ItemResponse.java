package br.com.encomendas.internal.encomenda.dto;

import java.math.BigDecimal;

public record ItemResponse(
        Long id,
        Long produtoId,
        String produto,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal,
        String personalizacao) {
}
