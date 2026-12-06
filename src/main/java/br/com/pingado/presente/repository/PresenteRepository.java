package br.com.pingado.presente.repository;

import br.com.pingado.presente.entidade.Presente;
import br.com.pingado.presente.entidade.StatusPresente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos presentes.
 */
public interface PresenteRepository extends JpaRepository<Presente, Long> {

    @EntityGraph(attributePaths = {"plano", "comprador"})
    Optional<Presente> findByCodigo(String codigo);

    @EntityGraph(attributePaths = {"plano"})
    List<Presente> findByCompradorIdOrderByCriadoEmDesc(Long compradorId);

    boolean existsByCodigo(String codigo);

    /** Marca como EXPIRADOS os presentes enviados que passaram da validade (rotina diária). */
    @Modifying
    @Query("""
            update Presente p set p.status = :expirado
            where p.status = :enviado and p.validadeResgate < :hoje
            """)
    int expirarVencidos(@Param("hoje") LocalDate hoje,
                        @Param("enviado") StatusPresente enviado,
                        @Param("expirado") StatusPresente expirado);
}
