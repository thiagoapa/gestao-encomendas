package br.com.encomendas.internal.cliente.service;

import br.com.encomendas.internal.cliente.dto.ClienteContatoRequestDTO;
import br.com.encomendas.internal.cliente.dto.ClienteRequestDTO;
import br.com.encomendas.internal.cliente.dto.ClienteResponseDTO;
import br.com.encomendas.internal.cliente.entity.Cliente;
import br.com.encomendas.internal.cliente.mapper.ClienteMapper;
import br.com.encomendas.internal.cliente.repository.ClienteRepository;
import br.com.encomendas.shared.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public ClienteResponseDTO cadastrar(ClienteRequestDTO dto) {
        Cliente salvo = clienteRepository.save(clienteMapper.toEntity(dto));
        return clienteMapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        return clienteMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional
    public ClienteResponseDTO atualizarContato(Long id, ClienteContatoRequestDTO dto) {
        Cliente cliente = buscarEntidadePorId(id);

        // PATCH parcial: campo não enviado mantém o valor atual
        String telefone = dto.telefone() != null ? dto.telefone() : cliente.getTelefone();
        String email = dto.email() != null ? dto.email() : cliente.getEmail();

        cliente.atualizarContato(telefone, email);
        return clienteMapper.toResponse(cliente);
    }

    /** Usado por outros módulos (ex.: encomenda) para obter o cliente. */
    @Transactional(readOnly = true)
    public Cliente buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}