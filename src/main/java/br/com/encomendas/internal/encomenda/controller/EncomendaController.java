package br.com.encomendas.internal.encomenda.controller;

import br.com.encomendas.internal.encomenda.dto.*;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import br.com.encomendas.internal.encomenda.service.EncomendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/encomendas")
public class EncomendaController {

    private final EncomendaService encomendaService;

    public EncomendaController(EncomendaService encomendaService) {
        this.encomendaService = encomendaService;
    }

    @PostMapping
    public ResponseEntity<EncomendaResponse> criar(@Valid @RequestBody CriarEncomendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.criar(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<EncomendaResponse>> listar(@RequestParam(required = false) StatusEncomenda status) {
        return ResponseEntity.ok(encomendaService.listar(status));
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoResponse>> historico(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.historico(id));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<EncomendaResponse> adicionarItem(@PathVariable Long id,
                                                           @Valid @RequestBody AdicionarItemRequest request) {
        return ResponseEntity.ok(encomendaService.adicionarItem(id, request));
    }

    @PutMapping("/{id}/data-entrega")
    public ResponseEntity<EncomendaResponse> definirDataEntrega(@PathVariable Long id,
                                                                @Valid @RequestBody DefinirDataEntregaRequest request) {
        return ResponseEntity.ok(encomendaService.definirDataEntrega(id, request));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<EncomendaResponse> confirmar(@PathVariable Long id,
                                                       @Valid @RequestBody ResponsavelRequest request) {
        return ResponseEntity.ok(encomendaService.confirmar(id, request));
    }
}
