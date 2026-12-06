package br.com.pingado.caixa.repository;

import br.com.pingado.caixa.entidade.Caixa;
import br.com.pingado.caixa.entidade.StatusCaixa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acesso às caixas.
 */
public interface CaixaRepository extends JpaRepository<Caixa, Long> {

    Optional<Caixa> findFirstByClienteIdAndStatusOrderByIdDesc(Long clienteId, StatusCaixa status);
}
