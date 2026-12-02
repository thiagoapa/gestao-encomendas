package br.com.encomendas.internal.financeiro.dto;

import br.com.encomendas.internal.encomenda.entity.FormaPagamento;
import br.com.encomendas.internal.encomenda.entity.TipoPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        BigDecimal valor,
        TipoPagamento tipo,
        FormaPagamento forma,
        LocalDateTime dataPagamento,
        String recebidoPor) {
}
