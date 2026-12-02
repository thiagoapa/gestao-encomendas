package br.com.encomendas.internal.financeiro.service;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.service.EncomendaService;
import br.com.encomendas.internal.financeiro.dto.RegistrarEntregaRequest;
import br.com.encomendas.internal.financeiro.dto.RegistrarPagamentoRequest;
import br.com.encomendas.internal.financeiro.dto.SituacaoFinanceiraResponse;
import br.com.encomendas.internal.financeiro.mapper.FinanceiroMapper;
import br.com.encomendas.internal.funcionario.service.FuncionarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pagamentos, situação financeira e entrega. As regras (não pagar acima do saldo,
 * não entregar com saldo pendente) estão na Encomenda; aqui só se busca e se chama.
 */
@Service
@Transactional
public class FinanceiroService {

    private final EncomendaService encomendaService;
    private final FuncionarioService funcionarioService;

    public FinanceiroService(EncomendaService encomendaService, FuncionarioService funcionarioService) {
        this.encomendaService = encomendaService;
        this.funcionarioService = funcionarioService;
    }

    public SituacaoFinanceiraResponse registrarPagamento(Long encomendaId, RegistrarPagamentoRequest request) {
        Encomenda encomenda = encomendaService.buscarEntidadePorId(encomendaId);
        encomenda.registrarPagamento(
                request.valor(),
                request.forma(),
                funcionarioService.buscarEntidadePorId(request.recebidoPorId()));
        return FinanceiroMapper.paraSituacao(encomenda);
    }

    @Transactional(readOnly = true)
    public SituacaoFinanceiraResponse consultarSituacao(Long encomendaId) {
        return FinanceiroMapper.paraSituacao(encomendaService.buscarEntidadePorId(encomendaId));
    }

    public SituacaoFinanceiraResponse registrarEntrega(Long encomendaId, RegistrarEntregaRequest request) {
        Encomenda encomenda = encomendaService.buscarEntidadePorId(encomendaId);
        encomenda.registrarEntrega(funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return FinanceiroMapper.paraSituacao(encomenda);
    }
}
