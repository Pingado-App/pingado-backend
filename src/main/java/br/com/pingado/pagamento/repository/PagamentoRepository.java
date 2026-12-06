package br.com.pingado.pagamento.repository;

import br.com.pingado.pagamento.entidade.Pagamento;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acesso aos pagamentos.
 */
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    /** Último pagamento de um pedido/presente (o mais recente vale). */
    Optional<Pagamento> findFirstByTipoReferenciaAndReferenciaIdOrderByIdDesc(TipoReferenciaPagamento tipo, Long referenciaId);

    Optional<Pagamento> findByIdAndClienteId(Long id, Long clienteId);
}
