package br.com.pingado.origem.repository;

import br.com.pingado.origem.entidade.Regiao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso às regiões produtoras.
 */
public interface RegiaoRepository extends JpaRepository<Regiao, Long> {

    List<Regiao> findAllByOrderByNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
