package br.com.encomendas.internal.producao.controller;

import br.com.encomendas.internal.producao.dto.*;
import br.com.encomendas.internal.producao.service.ProducaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/encomendas/{id}")
public class ProducaoController {

    private final ProducaoService producaoService;

    public ProducaoController(ProducaoService producaoService) {
        this.producaoService = producaoService;
    }

    @PostMapping("/equipe")
    public ResponseEntity<ProducaoResumoResponse> designarEquipe(
            @PathVariable Long id, @Valid @RequestBody DesignarEquipeRequest request) {
        return ResponseEntity.ok(producaoService.designarEquipe(id, request));
    }

    @PostMapping("/iniciar-producao")
    public ResponseEntity<ProducaoResumoResponse> iniciarProducao(
            @PathVariable Long id, @Valid @RequestBody OperadorProducaoRequest request) {
        return ResponseEntity.ok(producaoService.iniciarProducao(id, request));
    }

    @PatchMapping("/especificacao")
    public ResponseEntity<ProducaoResumoResponse> alterarEspecificacao(
            @PathVariable Long id, @Valid @RequestBody AlterarEspecificacaoRequest request) {
        return ResponseEntity.ok(producaoService.alterarEspecificacao(id, request));
    }

    @PostMapping("/confirmar-revisao")
    public ResponseEntity<ProducaoResumoResponse> confirmarRevisao(
            @PathVariable Long id, @Valid @RequestBody OperadorProducaoRequest request) {
        return ResponseEntity.ok(producaoService.confirmarRevisao(id, request));
    }

    @PostMapping("/pronta")
    public ResponseEntity<ProducaoResumoResponse> marcarComoPronta(
            @PathVariable Long id, @Valid @RequestBody OperadorProducaoRequest request) {
        return ResponseEntity.ok(producaoService.marcarComoPronta(id, request));
    }
}
