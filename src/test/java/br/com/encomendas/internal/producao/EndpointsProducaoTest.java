package br.com.encomendas.internal.producao;

import br.com.encomendas.internal.cliente.entity.*;
import br.com.encomendas.internal.encomenda.entity.*;
import br.com.encomendas.internal.funcionario.entity.*;
import br.com.encomendas.internal.produto.entity.Produto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** HTTP -> service -> domínio -> H2, com transações reais e leitura após o commit. */
@SpringBootTest
@AutoConfigureMockMvc
class EndpointsProducaoTest {

    @Autowired private MockMvc mvc;
    @Autowired private EntityManager em;
    @Autowired private PlatformTransactionManager transactionManager;

    private TransactionTemplate transacao;
    private Long encomendaId;
    private Long operadorId;
    private Long atendenteId;

    @BeforeEach
    void preparar() {
        transacao = new TransactionTemplate(transactionManager);
        transacao.executeWithoutResult(status -> {
            Funcionario atendente = new Funcionario("Atendente produção", Setor.ATENDIMENTO);
            Funcionario operador = new Funcionario("Operador produção", Setor.PRODUCAO);
            em.persist(atendente);
            em.persist(operador);
            Cliente cliente = new Cliente("Cliente produção", "83999990000", null, null, TipoCliente.PESSOA_FISICA);
            Produto produto = new Produto("Produto produção", null, new BigDecimal("40.00"), 2);
            CapacidadeDiaria dia = new CapacidadeDiaria(LocalDate.now().plusDays(7), 50);
            em.persist(cliente);
            em.persist(produto);
            em.persist(dia);
            Encomenda encomenda = new Encomenda(cliente, atendente, CanalAtendimento.WHATSAPP,
                    Ocasiao.CASAMENTO, "Caneca branca");
            encomenda.adicionarItem(produto, 10, null, atendente);
            encomenda.definirDataEntrega(dia, atendente);
            encomenda.confirmar(atendente);
            em.persist(encomenda);
            encomendaId = encomenda.getId();
            operadorId = operador.getId();
            atendenteId = atendente.getId();
        });
    }

    @AfterEach
    void limpar() {
        transacao.executeWithoutResult(status -> {
            Encomenda encomenda = em.find(Encomenda.class, encomendaId);
            Produto produto = encomenda.getItens().get(0).getProduto();
            CapacidadeDiaria dia = encomenda.getDiaEntrega();
            Cliente cliente = encomenda.getCliente();
            em.remove(encomenda);
            em.flush();
            em.remove(produto);
            em.remove(dia);
            em.remove(cliente);
            em.remove(em.find(Funcionario.class, operadorId));
            em.remove(em.find(Funcionario.class, atendenteId));
        });
    }

    @Test
    void fluxoCompletoComRevisaoERetrabalhoPersisteNoBanco() throws Exception {
        pagarSinal();
        postAcao("equipe", """
                {"operadorId": %d, "responsavelId": %d}
                """.formatted(operadorId, atendenteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipeProducaoIds[0]").value(operadorId));

        postAcao("iniciar-producao", operador())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_PRODUCAO"))
                .andExpect(jsonPath("$.confirmadaPelaProducao").value(true))
                .andExpect(jsonPath("$.confirmadaPorId").value(operadorId));

        revisar("Caneca dourada").andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value(2))
                .andExpect(jsonPath("$.confirmadaPelaProducao").value(false))
                .andExpect(jsonPath("$.confirmadaPorId").isEmpty());
        postAcao("pronta", operador()).andExpect(status().isUnprocessableEntity());
        postAcao("confirmar-revisao", operador()).andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmadaPelaProducao").value(true));
        postAcao("pronta", operador()).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRONTO"));

        revisar("Caneca azul").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_PRODUCAO"))
                .andExpect(jsonPath("$.quantidadeRetrabalhos").value(1))
                .andExpect(jsonPath("$.versao").value(3));
        postAcao("confirmar-revisao", operador()).andExpect(status().isOk());
        postAcao("pronta", operador()).andExpect(status().isOk());

        transacao.executeWithoutResult(status -> {
            Encomenda encomenda = em.find(Encomenda.class, encomendaId);
            assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.PRONTO);
            assertThat(encomenda.getQuantidadeRetrabalhos()).isEqualTo(1);
            assertThat(encomenda.getEquipeProducao()).extracting(Funcionario::getId).containsExactly(operadorId);
            assertThat(encomenda.getOrdemProducao().getEspecificacaoTecnica()).isEqualTo("Caneca azul");
            assertThat(encomenda.getOrdemProducao().getVersao()).isEqualTo(3);
            assertThat(encomenda.getOrdemProducao().getConfirmadaPor().getId()).isEqualTo(operadorId);
            assertThat(encomenda.getHistorico()).extracting(RegistroAlteracao::getTipo)
                    .contains(TipoAlteracao.EQUIPE, TipoAlteracao.ESPECIFICACAO, TipoAlteracao.STATUS);
        });
    }

    @Test
    void naoIniciaSemSinalNemComFuncionarioDeOutroSetor() throws Exception {
        postAcao("iniciar-producao", operador()).andExpect(status().isUnprocessableEntity());
        pagarSinal();
        postAcao("iniciar-producao", "{\"operadorId\": " + atendenteId + "}")
                .andExpect(status().isUnprocessableEntity());
        transacao.executeWithoutResult(status -> {
            Encomenda encomenda = em.find(Encomenda.class, encomendaId);
            assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.PENDENTE);
            assertThat(encomenda.getEquipeProducao()).isEmpty();
            assertThat(encomenda.getOrdemProducao().isConfirmadaPelaProducao()).isFalse();
        });
    }

    @Test
    void rejeitaEquipeDuplicadaEOperadorInativo() throws Exception {
        String equipe = "{\"operadorId\": %d, \"responsavelId\": %d}".formatted(operadorId, atendenteId);
        postAcao("equipe", equipe).andExpect(status().isOk());
        postAcao("equipe", equipe).andExpect(status().isUnprocessableEntity());
        transacao.executeWithoutResult(status -> em.find(Funcionario.class, operadorId).desativar());
        pagarSinal();
        postAcao("iniciar-producao", operador()).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void falhaNoResponsavelReverteRevisaoEAuditoria() throws Exception {
        transacao.executeWithoutResult(status -> em.find(Funcionario.class, atendenteId).desativar());
        revisar("Nova especificação").andExpect(status().isUnprocessableEntity());
        transacao.executeWithoutResult(status -> {
            Encomenda encomenda = em.find(Encomenda.class, encomendaId);
            assertThat(encomenda.getOrdemProducao().getVersao()).isEqualTo(1);
            assertThat(encomenda.getOrdemProducao().getEspecificacaoTecnica()).isEqualTo("Caneca branca");
            assertThat(encomenda.getHistorico()).noneMatch(r -> r.getTipo() == TipoAlteracao.ESPECIFICACAO);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"equipe", "iniciar-producao", "confirmar-revisao", "pronta", "especificacao"})
    void validaCamposEEncomendaInexistente(String acao) throws Exception {
        requisitar(encomendaId, acao, "{}").andExpect(status().isBadRequest());
        String corpo = acao.equals("especificacao")
                ? "{\"novaEspecificacao\": \"Nova\", \"responsavelId\": " + atendenteId + "}"
                : "{\"operadorId\": %d, \"responsavelId\": %d}".formatted(operadorId, atendenteId);
        requisitar(Long.MAX_VALUE, acao, corpo).andExpect(status().isNotFound());
    }

    @Test
    void validaEspecificacaoEFuncionarioInexistente() throws Exception {
        revisar(" ").andExpect(status().isBadRequest());
        revisar("a".repeat(4001)).andExpect(status().isBadRequest());
        postAcao("iniciar-producao", "{\"operadorId\": -1}").andExpect(status().isBadRequest());
        postAcao("iniciar-producao", "{\"operadorId\": " + Long.MAX_VALUE + "}")
                .andExpect(status().isNotFound());
        mvc.perform(patch("/encomendas/{id}/especificacao", encomendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"novaEspecificacao\": \"Nova\", \"responsavelId\": " + Long.MAX_VALUE + "}"))
                .andExpect(status().isNotFound());
    }

    private void pagarSinal() {
        transacao.executeWithoutResult(status -> em.find(Encomenda.class, encomendaId)
                .registrarPagamento(new BigDecimal("200.00"), FormaPagamento.PIX,
                        em.find(Funcionario.class, atendenteId)));
    }

    private String operador() {
        return "{\"operadorId\": " + operadorId + "}";
    }

    private ResultActions revisar(String especificacao) throws Exception {
        return requisitar(encomendaId, "especificacao",
                "{\"novaEspecificacao\": \"" + especificacao + "\", \"responsavelId\": " + atendenteId + "}");
    }

    private ResultActions postAcao(String acao, String corpo) throws Exception {
        return requisitar(encomendaId, acao, corpo);
    }

    private ResultActions requisitar(Long id, String acao, String corpo) throws Exception {
        var request = acao.equals("especificacao")
                ? patch("/encomendas/{id}/{acao}", id, acao)
                : post("/encomendas/{id}/{acao}", id, acao);
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
}
