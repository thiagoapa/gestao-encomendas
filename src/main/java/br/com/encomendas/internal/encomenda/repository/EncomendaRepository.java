package br.com.encomendas.internal.encomenda.repository;

import br.com.encomendas.internal.encomenda.entity.Encomenda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EncomendaRepository extends JpaRepository<Encomenda, Long> {
}