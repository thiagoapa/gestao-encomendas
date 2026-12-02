package br.com.encomendas.internal.financeiro.mapper;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.Pagamento;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.com.encomendas.internal.financeiro.dto.PagamentoResponse;
import br.com.encomendas.internal.financeiro.dto.SituacaoFinanceiraResponse;

public final class FinanceiroMapper {

    private FinanceiroMapper() {
    }

    public static SituacaoFinanceiraResponse paraSituacao(Encomenda encomenda) {
        boolean podeEntregar = encomenda.getStatus() == StatusEncomenda.PRONTO
                && encomenda.calcularSaldoPendente().signum() == 0;
        return new SituacaoFinanceiraResponse(
                encomenda.getId(),
                encomenda.getStatus(),
                encomenda.calcularValorTotal(),
                encomenda.calcularValorSinal(),
                encomenda.sinalQuitado(),
                encomenda.calcularTotalPago(),
                encomenda.calcularSaldoPendente(),
                podeEntregar,
                encomenda.getDataEntregaRealizada(),
                encomenda.getPagamentos().stream().map(FinanceiroMapper::paraPagamento).toList()
        );
    }

    public static PagamentoResponse paraPagamento(Pagamento pagamento) {
        return new PagamentoResponse(
                pagamento.getValor(),
                pagamento.getTipo(),
                pagamento.getForma(),
                pagamento.getDataPagamento(),
                pagamento.getRecebidoPor().getNome()
        );
    }
}
