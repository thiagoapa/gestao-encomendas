package br.com.encomendas.internal.producao.dto;

import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import java.util.List;

public record ProducaoResumoResponse(
        Long id,
        StatusEncomenda status,
        String especificacaoTecnica,
        int versao,
        boolean confirmadaPelaProducao,
        Long confirmadaPorId,
        List<Long> equipeProducaoIds,
        int quantidadeRetrabalhos
) {
}
