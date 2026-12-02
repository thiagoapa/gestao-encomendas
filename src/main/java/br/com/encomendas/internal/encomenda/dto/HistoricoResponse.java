package br.com.encomendas.internal.encomenda.dto;

import br.com.encomendas.internal.encomenda.entity.TipoAlteracao;

import java.time.LocalDateTime;

/** Uma linha da trilha: quem fez, quando e o quê. */
public record HistoricoResponse(
        LocalDateTime dataHora,
        String responsavel,
        TipoAlteracao tipo,
        String descricao) {
}
