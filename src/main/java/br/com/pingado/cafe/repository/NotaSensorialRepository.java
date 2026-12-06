package br.com.pingado.cafe.repository;

import br.com.pingado.cafe.entidade.NotaSensorial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso às notas sensoriais.
 */
public interface NotaSensorialRepository extends JpaRepository<NotaSensorial, Long> {

    List<NotaSensorial> findAllByOrderByCategoriaAscNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);
}
