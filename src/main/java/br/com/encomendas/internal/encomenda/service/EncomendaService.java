package br.com.encomendas.internal.encomenda.service;

import br.com.encomendas.internal.cliente.service.ClienteService;
import br.com.encomendas.internal.encomenda.dto.*;
import br.com.encomendas.internal.encomenda.entity.CapacidadeDiaria;
import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.com.encomendas.internal.encomenda.mapper.EncomendaMapper;
import br.com.encomendas.internal.encomenda.repository.CapacidadeDiariaRepository;
import br.com.encomendas.internal.encomenda.repository.EncomendaRepository;
import br.com.encomendas.internal.funcionario.service.FuncionarioService;
import br.com.encomendas.internal.produto.service.ProdutoService;
import br.com.encomendas.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EncomendaService {

    /** Pontos de produção por dia quando o dia ainda não tem agenda (a confirmar com o dono). */
    static final int CAPACIDADE_PADRAO_POR_DIA = 50;

    private final EncomendaRepository encomendaRepository;
    private final CapacidadeDiariaRepository capacidadeRepository;
    private final ClienteService clienteService;
    private final FuncionarioService funcionarioService;
    private final ProdutoService produtoService;

    public EncomendaService(EncomendaRepository encomendaRepository,
                            CapacidadeDiariaRepository capacidadeRepository,
                            ClienteService clienteService,
                            FuncionarioService funcionarioService,
                            ProdutoService produtoService) {
        this.encomendaRepository = encomendaRepository;
        this.capacidadeRepository = capacidadeRepository;
        this.clienteService = clienteService;
        this.funcionarioService = funcionarioService;
        this.produtoService = produtoService;
    }

    public EncomendaResponse criar(CriarEncomendaRequest request) {
        Encomenda encomenda = new Encomenda(
                clienteService.buscarEntidadePorId(request.clienteId()),
                funcionarioService.buscarEntidadePorId(request.atendenteId()),
                request.canalOrigem(),
                request.ocasiao(),
                request.especificacao());
        encomendaRepository.save(encomenda);
        return EncomendaMapper.paraResposta(encomenda);
    }

    @Transactional(readOnly = true)
    public EncomendaResponse buscarPorId(Long id) {
        return EncomendaMapper.paraResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<EncomendaResponse> listar(StatusEncomenda status) {
        List<Encomenda> encomendas = status == null
                ? encomendaRepository.findAll()
                : encomendaRepository.findByStatus(status);
        return encomendas.stream().map(EncomendaMapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> historico(Long id) {
        return buscarEntidadePorId(id).getHistorico().stream().map(EncomendaMapper::paraHistorico).toList();
    }

    public EncomendaResponse adicionarItem(Long id, AdicionarItemRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.adicionarItem(
                produtoService.buscarEntidadePorId(request.produtoId()),
                request.quantidade(),
                request.personalizacao(),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return EncomendaMapper.paraResposta(encomenda);
    }

    public EncomendaResponse definirDataEntrega(Long id, DefinirDataEntregaRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.definirDataEntrega(
                buscarOuCriarDia(request.data()),
                funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return EncomendaMapper.paraResposta(encomenda);
    }

    public EncomendaResponse confirmar(Long id, ResponsavelRequest request) {
        Encomenda encomenda = buscarEntidadePorId(id);
        encomenda.confirmar(funcionarioService.buscarEntidadePorId(request.responsavelId()));
        return EncomendaMapper.paraResposta(encomenda);
    }

    /** Usado por outros módulos (ex.: financeiro) para obter a encomenda. */
    @Transactional(readOnly = true)
    public Encomenda buscarEntidadePorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }

    /** A agenda de um dia nasce na primeira vez que alguém marca entrega nele. */
    private CapacidadeDiaria buscarOuCriarDia(LocalDate data) {
        return capacidadeRepository.findByData(data)
                .orElseGet(() -> capacidadeRepository.save(new CapacidadeDiaria(data, CAPACIDADE_PADRAO_POR_DIA)));
    }
}
