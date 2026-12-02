package br.com.encomendas.internal.producao.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OperadorProducaoRequest(@NotNull @Positive Long operadorId) {
}
