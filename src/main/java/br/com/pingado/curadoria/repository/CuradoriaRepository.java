package br.com.pingado.curadoria.repository;

import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.entidade.StatusCuradoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Acesso às curadorias mensais.
 */
public interface CuradoriaRepository extends JpaRepository<Curadoria, Long> {

    Optional<Curadoria> findByMesReferencia(YearMonth mes);

    Optional<Curadoria> findByMesReferenciaAndStatus(YearMonth mes, StatusCuradoria status);

    /** Mais recente publicada até o mês informado (fallback quando o mês atual ainda não tem curadoria). */
    Optional<Curadoria> findFirstByStatusAndMesReferenciaLessThanEqualOrderByMesReferenciaDesc(
            StatusCuradoria status, YearMonth mes);

    List<Curadoria> findByStatusOrderByMesReferenciaDesc(StatusCuradoria status);

    List<Curadoria> findAllByOrderByMesReferenciaDesc();

    boolean existsByMesReferencia(YearMonth mes);

    boolean existsByMesReferenciaAndIdNot(YearMonth mes, Long id);
}
