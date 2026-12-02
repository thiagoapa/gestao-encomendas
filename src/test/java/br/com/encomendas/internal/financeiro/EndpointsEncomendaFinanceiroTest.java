package br.com.encomendas.internal.financeiro;

import br.com.encomendas.internal.cliente.entity.Cliente;
import br.com.encomendas.internal.cliente.entity.TipoCliente;
import br.com.encomendas.internal.funcionario.entity.Funcionario;
import br.com.encomendas.internal.funcionario.entity.Setor;
import br.com.encomendas.internal.produto.entity.Produto;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * A história da Ana, ponta a ponta pela API: bolo de R$ 500, paga o sinal,
 * a produção faz, a entrega é bloqueada até quitar o saldo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EndpointsEncomendaFinanceiroTest {

    @Autowired private MockMvc mvc;
    @Autowired private EntityManager em;
    @Autowired private PlatformTransactionManager transactionManager;

    private Long clienteId;
    private Long atendenteId;
    private Long operadorId;
    private Long produtoId;

    @BeforeEach
    void preparar() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            Cliente cliente = new Cliente("Ana Souza", "83988887777", null, null, TipoCliente.PESSOA_FISICA);
            Funcionario atendente = new Funcionario("Atendente financeiro", Setor.ATENDIMENTO);
            Funcionario operador = new Funcionario("Operador financeiro", Setor.PRODUCAO);
            Produto produto = new Produto("Bolo casamento " + System.nanoTime(), null, new BigDecimal("250.00"), 5);
            em.persist(cliente);
            em.persist(atendente);
            em.persist(operador);
            em.persist(produto);
            clienteId = cliente.getId();
            atendenteId = atendente.getId();
            operadorId = operador.getId();
            produtoId = produto.getId();
        });
    }

    @Test
    void fluxoCompletoEntregaSoDepoisDeQuitar() throws Exception {
        Long id = criarEncomendaConfirmada();

        pagar(id, "250.00").andExpect(status().isCreated())
                .andExpect(jsonPath("$.pagamentos[0].tipo").value("SINAL"))
                .andExpect(jsonPath("$.saldoPendente").value(250.00))
                .andExpect(jsonPath("$.sinalQuitado").value(true));

        acao("/encomendas/{id}/iniciar-producao", id, "{\"operadorId\": " + operadorId + "}")
                .andExpect(status().isOk());
        acao("/encomendas/{id}/pronta", id, "{\"operadorId\": " + operadorId + "}")
                .andExpect(jsonPath("$.status").value("PRONTO"));

        mvc.perform(get("/encomendas/{id}/situacao-financeira", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podeEntregar").value(false));

        entregar(id).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Saldo pendente")));

        pagar(id, "250.00").andExpect(status().isCreated())
                .andExpect(jsonPath("$.pagamentos[1].tipo").value("QUITACAO"))
                .andExpect(jsonPath("$.saldoPendente").value(0.0))
                .andExpect(jsonPath("$.podeEntregar").value(true));

        entregar(id).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"))
                .andExpect(jsonPath("$.dataEntregaRealizada").isNotEmpty());

        mvc.perform(get("/encomendas/{id}/historico", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("CRIACAO"));
    }

    @Test
    void recusaPagamentoAcimaDoSaldoEAntesDeConfirmar() throws Exception {
        Long rascunho = criarEncomenda();
        pagar(rascunho, "10.00").andExpect(status().isUnprocessableEntity());

        Long id = criarEncomendaConfirmada();
        pagar(id, "600.00").andExpect(status().isUnprocessableEntity());
        pagar(id, "0").andExpect(status().isBadRequest());
    }

    @Test
    void naoConfirmaSemItensNemDataEValidaCampos() throws Exception {
        Long id = criarEncomenda();
        acao("/encomendas/{id}/confirmar", id, "{\"responsavelId\": " + atendenteId + "}")
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/encomendas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/encomendas/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
        mvc.perform(get("/encomendas").param("status", "RASCUNHO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("RASCUNHO"));
    }

    // ---------- ajudantes ----------

    private Long criarEncomenda() throws Exception {
        String corpo = """
                {"clienteId": %d, "atendenteId": %d, "canalOrigem": "WHATSAPP",
                 "ocasiao": "CASAMENTO", "especificacao": "Bolo branco, 2 andares"}
                """.formatted(clienteId, atendenteId);
        String resposta = mvc.perform(post("/encomendas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private Long criarEncomendaConfirmada() throws Exception {
        Long id = criarEncomenda();
        acao("/encomendas/{id}/itens", id, """
                {"produtoId": %d, "quantidade": 2, "responsavelId": %d}
                """.formatted(produtoId, atendenteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(500.00));
        mvc.perform(put("/encomendas/{id}/data-entrega", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": \"%s\", \"responsavelId\": %d}"
                                .formatted(LocalDate.now().plusDays(20), atendenteId)))
                .andExpect(status().isOk());
        acao("/encomendas/{id}/confirmar", id, "{\"responsavelId\": " + atendenteId + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDENTE"));
        return id;
    }

    private ResultActions pagar(Long id, String valor) throws Exception {
        return acao("/encomendas/{id}/pagamentos", id, """
                {"valor": %s, "forma": "PIX", "recebidoPorId": %d}
                """.formatted(valor, atendenteId));
    }

    private ResultActions entregar(Long id) throws Exception {
        return acao("/encomendas/{id}/entrega", id, "{\"responsavelId\": " + atendenteId + "}");
    }

    private ResultActions acao(String url, Long id, String corpo) throws Exception {
        return mvc.perform(post(url, id)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
}
