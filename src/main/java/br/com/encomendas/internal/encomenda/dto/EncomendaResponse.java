package br.com.encomendas.internal.encomenda.dto;

import br.com.encomendas.internal.encomenda.entity.CanalAtendimento;
import br.com.encomendas.internal.encomenda.entity.Ocasiao;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** A "ficha única": o atendente responde o cliente olhando só esta resposta. */
public record EncomendaResponse(
        Long id,
        Long clienteId,
        String cliente,
        StatusEncomenda status,
        CanalAtendimento canalOrigem,
        Ocasiao ocasiao,
        LocalDate dataEntregaPrevista,
        String especificacao,
        int versaoEspecificacao,
        List<ItemResponse> itens,
        BigDecimal valorTotal,
        BigDecimal valorSinal,
        BigDecimal totalPago,
        BigDecimal saldoPendente) {
}
