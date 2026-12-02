package br.com.encomendas.internal.cliente.mapper;

import br.com.encomendas.internal.cliente.dto.ClienteRequestDTO;
import br.com.encomendas.internal.cliente.dto.ClienteResponseDTO;
import br.com.encomendas.internal.cliente.entity.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequestDTO dto) {
        return new Cliente(
                dto.nome(),
                dto.telefone(),
                dto.email(),
                dto.documento(),
                dto.tipo()
        );
    }

    public ClienteResponseDTO toResponse(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getDocumento(),
                cliente.getTipo(),
                cliente.getDataCadastro()
        );
    }
}