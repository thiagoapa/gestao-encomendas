package br.com.encomendas.internal.cliente.controller;

import br.com.encomendas.internal.cliente.dto.ClienteContatoRequestDTO;
import br.com.encomendas.internal.cliente.dto.ClienteRequestDTO;
import br.com.encomendas.internal.cliente.dto.ClienteResponseDTO;
import br.com.encomendas.internal.cliente.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // CADASTRAR CLIENTE
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> cadastrar(@RequestBody @Valid ClienteRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.cadastrar(dto));
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    // LISTAR TODOS
    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    // ATUALIZAR CONTATO (telefone e/ou email)
    @PatchMapping("/{id}/contato")
    public ResponseEntity<ClienteResponseDTO> atualizarContato(
            @PathVariable Long id,
            @RequestBody @Valid ClienteContatoRequestDTO dto) {
        return ResponseEntity.ok(clienteService.atualizarContato(id, dto));
    }
}