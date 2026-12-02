package br.com.encomendas.internal.financeiro.dto;

import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Responde na hora: quanto custa, quanto já pagou, quanto falta e se pode entregar. */
public record SituacaoFinanceiraResponse(
        Long encomendaId,
        StatusEncomenda status,
        BigDecimal valorTotal,
        BigDecimal valorSinal,
        boolean sinalQuitado,
        BigDecimal totalPago,
        BigDecimal saldoPendente,
        boolean podeEntregar,
        LocalDateTime dataEntregaRealizada,
        List<PagamentoResponse> pagamentos) {
}
