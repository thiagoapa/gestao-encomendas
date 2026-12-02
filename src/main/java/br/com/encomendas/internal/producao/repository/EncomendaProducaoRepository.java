package br.com.encomendas.internal.producao.repository;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import org.springframework.data.repository.Repository;
import java.util.Optional;

/**
 * Consulta mínima do módulo de produção enquanto o service de pedidos não está disponível.
 * As alterações são persistidas pelo dirty checking na transação do ProducaoService.
 */
public interface EncomendaProducaoRepository extends Repository<Encomenda, Long> {
    Optional<Encomenda> findById(Long id);
}
