package br.com.encomendas.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Corpo das ações que só precisam saber quem está fazendo (ex.: confirmar, entregar). */
public record ResponsavelRequest(@NotNull @Positive Long responsavelId) {
}
