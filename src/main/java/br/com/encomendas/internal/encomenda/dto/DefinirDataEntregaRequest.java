package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record DefinirDataEntregaRequest(
        @NotNull LocalDate data,
        @NotNull @Positive Long responsavelId) {
}
