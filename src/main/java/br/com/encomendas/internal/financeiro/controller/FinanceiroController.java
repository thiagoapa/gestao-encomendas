package br.com.encomendas.internal.financeiro.controller;

import br.com.encomendas.internal.financeiro.dto.RegistrarEntregaRequest;
import br.com.encomendas.internal.financeiro.dto.RegistrarPagamentoRequest;
import br.com.encomendas.internal.financeiro.dto.SituacaoFinanceiraResponse;
import br.com.encomendas.internal.financeiro.service.FinanceiroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/encomendas/{id}")
public class FinanceiroController {

    private final FinanceiroService financeiroService;

    public FinanceiroController(FinanceiroService financeiroService) {
        this.financeiroService = financeiroService;
    }

    @PostMapping("/pagamentos")
    public ResponseEntity<SituacaoFinanceiraResponse> registrarPagamento(
            @PathVariable Long id, @Valid @RequestBody RegistrarPagamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeiroService.registrarPagamento(id, request));
    }

    @GetMapping("/situacao-financeira")
    public ResponseEntity<SituacaoFinanceiraResponse> consultarSituacao(@PathVariable Long id) {
        return ResponseEntity.ok(financeiroService.consultarSituacao(id));
    }

    @PostMapping("/entrega")
    public ResponseEntity<SituacaoFinanceiraResponse> registrarEntrega(
            @PathVariable Long id, @Valid @RequestBody RegistrarEntregaRequest request) {
        return ResponseEntity.ok(financeiroService.registrarEntrega(id, request));
    }
}
