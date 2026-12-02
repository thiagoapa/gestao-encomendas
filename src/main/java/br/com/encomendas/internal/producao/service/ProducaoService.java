package br.com.encomendas.internal.producao.service;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.funcionario.service.FuncionarioService;
import br.com.encomendas.internal.producao.dto.*;
import br.com.encomendas.internal.producao.mapper.ProducaoMapper;
import br.com.encomendas.internal.producao.repository.EncomendaProducaoRepository;
import br.com.encomendas.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProducaoService {

    private final EncomendaProducaoRepository encomendaRepository;
    private final FuncionarioService funcionarioService;

    public ProducaoService(EncomendaProducaoRepository encomendaRepository, FuncionarioService funcionarioService) {
        this.encomendaRepository = encomendaRepository;
        this.funcionarioService = funcionarioService;
    }

    public ProducaoResumoResponse designarEquipe(Long id, DesignarEquipeRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.designarParaProducao(
                funcionarioService.buscarEntidadePorId(request.operadorId()),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return ProducaoMapper.paraResumoResposta(encomenda);
    }

    public ProducaoResumoResponse iniciarProducao(Long id, OperadorProducaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.iniciarProducao(funcionarioService.buscarEntidadePorId(request.operadorId()));
        return ProducaoMapper.paraResumoResposta(encomenda);
    }

    public ProducaoResumoResponse alterarEspecificacao(Long id, AlterarEspecificacaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.alterarEspecificacao(request.novaEspecificacao(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return ProducaoMapper.paraResumoResposta(encomenda);
    }

    public ProducaoResumoResponse confirmarRevisao(Long id, OperadorProducaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.confirmarRevisaoNaProducao(funcionarioService.buscarEntidadePorId(request.operadorId()));
        return ProducaoMapper.paraResumoResposta(encomenda);
    }

    public ProducaoResumoResponse marcarComoPronta(Long id, OperadorProducaoRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.marcarComoPronta(funcionarioService.buscarEntidadePorId(request.operadorId()));
        return ProducaoMapper.paraResumoResposta(encomenda);
    }

    private Encomenda buscarEntidadePorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }
}
