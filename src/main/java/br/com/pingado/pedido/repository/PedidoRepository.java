package br.com.pingado.pedido.repository;

import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Acesso aos pedidos.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Page<Pedido> findByClienteIdOrderByCriadoEmDesc(Long clienteId, Pageable pageable);

    Optional<Pedido> findByIdAndClienteId(Long id, Long clienteId);

    /** Último pedido do cliente num status (usado para achar a última caixa entregue). */
    Optional<Pedido> findFirstByClienteIdAndStatusOrderByEntregueEmDesc(Long clienteId, StatusPedido status);

    @Query("""
            select p from Pedido p
            where (:status is null or p.status = :status)
              and (:tipo is null or p.tipo = :tipo)
            """)
    Page<Pedido> buscar(@Param("status") StatusPedido status, @Param("tipo") TipoPedido tipo, Pageable pageable);
}
