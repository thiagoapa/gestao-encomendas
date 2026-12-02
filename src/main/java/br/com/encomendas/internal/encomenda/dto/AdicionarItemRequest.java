package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AdicionarItemRequest(
        @NotNull @Positive Long produtoId,
        @NotNull @Positive Integer quantidade,
        @Size(max = 500) String personalizacao,
        @NotNull @Positive Long responsavelId) {
}
