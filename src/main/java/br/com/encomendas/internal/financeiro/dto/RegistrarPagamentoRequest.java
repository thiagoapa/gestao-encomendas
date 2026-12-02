package br.com.encomendas.internal.financeiro.dto;

import br.com.encomendas.internal.encomenda.entity.FormaPagamento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** O tipo (SINAL, PARCIAL, QUITACAO) não vem do cliente: a encomenda decide. */
public record RegistrarPagamentoRequest(
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal valor,
        @NotNull FormaPagamento forma,
        @NotNull @Positive Long recebidoPorId) {
}
