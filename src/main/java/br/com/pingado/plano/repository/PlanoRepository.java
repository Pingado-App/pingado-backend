package br.com.pingado.plano.repository;

import br.com.pingado.plano.entidade.Plano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso aos planos.
 */
public interface PlanoRepository extends JpaRepository<Plano, Long> {

    List<Plano> findByAtivoTrueOrderByQuantidadePacotesAsc();

    List<Plano> findAllByOrderByQuantidadePacotesAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
