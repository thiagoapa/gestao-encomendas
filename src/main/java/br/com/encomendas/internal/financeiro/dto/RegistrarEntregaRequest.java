package br.com.encomendas.internal.financeiro.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RegistrarEntregaRequest(@NotNull @Positive Long responsavelId) {
}
