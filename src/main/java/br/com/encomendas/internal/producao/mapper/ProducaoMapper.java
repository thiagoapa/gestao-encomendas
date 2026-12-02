package br.com.encomendas.internal.producao.mapper;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.OrdemProducao;
import br.com.encomendas.internal.funcionario.entity.Funcionario;
import br.com.encomendas.internal.producao.dto.ProducaoResumoResponse;

public final class ProducaoMapper {

    private ProducaoMapper() {
    }

    public static ProducaoResumoResponse paraResumoResposta(Encomenda encomenda) {
        OrdemProducao ordem = encomenda.getOrdemProducao();
        return new ProducaoResumoResponse(
                encomenda.getId(),
                encomenda.getStatus(),
                ordem.getEspecificacaoTecnica(),
                ordem.getVersao(),
                ordem.isConfirmadaPelaProducao(),
                ordem.getConfirmadaPor() == null ? null : ordem.getConfirmadaPor().getId(),
                encomenda.getEquipeProducao().stream().map(Funcionario::getId).sorted().toList(),
                encomenda.getQuantidadeRetrabalhos()
        );
    }
}
