package br.com.encomendas.internal.encomenda.mapper;

import br.com.encomendas.internal.encomenda.dto.EncomendaResponse;
import br.com.encomendas.internal.encomenda.dto.HistoricoResponse;
import br.com.encomendas.internal.encomenda.dto.ItemResponse;
import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.ItemEncomenda;
import br.com.encomendas.internal.encomenda.entity.RegistroAlteracao;

public final class EncomendaMapper {

    private EncomendaMapper() {
    }

    public static EncomendaResponse paraResposta(Encomenda encomenda) {
        return new EncomendaResponse(
                encomenda.getId(),
                encomenda.getCliente().getId(),
                encomenda.getCliente().getNome(),
                encomenda.getStatus(),
                encomenda.getCanalOrigem(),
                encomenda.getOcasiao(),
                encomenda.getDataEntregaPrevista(),
                encomenda.getOrdemProducao().getEspecificacaoTecnica(),
                encomenda.getOrdemProducao().getVersao(),
                encomenda.getItens().stream().map(EncomendaMapper::paraItem).toList(),
                encomenda.calcularValorTotal(),
                encomenda.calcularValorSinal(),
                encomenda.calcularTotalPago(),
                encomenda.calcularSaldoPendente()
        );
    }

    public static ItemResponse paraItem(ItemEncomenda item) {
        return new ItemResponse(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.calcularSubtotal(),
                item.getPersonalizacao()
        );
    }

    public static HistoricoResponse paraHistorico(RegistroAlteracao registro) {
        return new HistoricoResponse(
                registro.getDataHora(),
                registro.getResponsavel().getNome(),
                registro.getTipo(),
                registro.getDescricao()
        );
    }
}
