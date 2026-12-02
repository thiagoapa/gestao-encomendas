package br.com.encomendas.internal.encomenda.repository;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import br.com.encomendas.internal.encomenda.entity.StatusEncomenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EncomendaRepository extends JpaRepository<Encomenda, Long> {

    List<Encomenda> findByStatus(StatusEncomenda status);
}
