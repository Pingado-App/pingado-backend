package br.com.pingado.avaliacao.repository;

import br.com.pingado.avaliacao.entidade.AvaliacaoCafe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Acesso às avaliações de café.
 */
public interface AvaliacaoCafeRepository extends JpaRepository<AvaliacaoCafe, Long> {

    List<AvaliacaoCafe> findByClienteIdAndPedidoId(Long clienteId, Long pedidoId);

    Optional<AvaliacaoCafe> findByClienteIdAndCafeIdAndPedidoId(Long clienteId, Long cafeId, Long pedidoId);
}
