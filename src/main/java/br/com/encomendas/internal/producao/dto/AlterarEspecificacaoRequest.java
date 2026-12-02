package br.com.encomendas.internal.producao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AlterarEspecificacaoRequest(
        @NotBlank @Size(max = 4000) String novaEspecificacao,
        @NotNull @Positive Long responsavelId
) {
}
