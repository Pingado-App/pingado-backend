package br.com.pingado.assinatura.repository;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.OrigemAssinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Acesso às assinaturas.
 */
public interface AssinaturaRepository extends JpaRepository<Assinatura, Long> {

    @EntityGraph(attributePaths = {"plano", "endereco"})
    List<Assinatura> findByClienteIdOrderByCriadaEmDesc(Long clienteId);

    @EntityGraph(attributePaths = {"plano", "endereco", "cliente"})
    Optional<Assinatura> findByIdAndClienteId(Long id, Long clienteId);

    boolean existsByClienteIdAndOrigemAndStatusIn(Long clienteId, OrigemAssinatura origem,
                                                 Collection<StatusAssinatura> status);

    /** Ids das assinaturas que precisam ser processadas na renovação de {@code data}. */
    @Query("""
            select a.id from Assinatura a
            where a.status in :status and a.proximaRenovacao <= :data
            order by a.id
            """)
    List<Long> idsParaRenovar(@Param("status") Collection<StatusAssinatura> status, @Param("data") LocalDate data);

    /** Assinantes que devem receber o e-mail da curadoria publicada (RN08). */
    @EntityGraph(attributePaths = {"cliente"})
    List<Assinatura> findByStatus(StatusAssinatura status);

    @EntityGraph(attributePaths = {"plano", "cliente"})
    Page<Assinatura> findByStatusOrderByCriadaEmDesc(StatusAssinatura status, Pageable pageable);

    @EntityGraph(attributePaths = {"plano", "cliente"})
    Page<Assinatura> findAllByOrderByCriadaEmDesc(Pageable pageable);
}
