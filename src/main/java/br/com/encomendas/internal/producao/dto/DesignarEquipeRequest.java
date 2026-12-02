package br.com.encomendas.internal.producao.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DesignarEquipeRequest(
        @NotNull @Positive Long operadorId,
        @NotNull @Positive Long responsavelId
) {
}
