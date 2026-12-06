package br.com.pingado.cafe.repository;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.StatusCafe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

/**
 * Acesso aos cafés. Os filtros dinâmicos do catálogo ficam em {@link CafeSpecifications}.
 */
public interface CafeRepository extends JpaRepository<Cafe, Long>, JpaSpecificationExecutor<Cafe> {

    /** Busca paginada com filtros, já trazendo fazenda e região na mesma consulta. */
    @Override
    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao"})
    @NonNull
    Page<Cafe> findAll(@NonNull Specification<Cafe> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao", "fazenda.parceiro"})
    Optional<Cafe> findBySlug(String slug);

    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao", "fazenda.parceiro"})
    Optional<Cafe> findWithFazendaById(Long id);

    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao"})
    List<Cafe> findByFazendaIdAndStatusOrderByNomeAsc(Long fazendaId, StatusCafe status);

    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao"})
    List<Cafe> findByFazendaIdOrderByCriadoEmDesc(Long fazendaId);

    @EntityGraph(attributePaths = {"fazenda", "fazenda.regiao", "fazenda.parceiro"})
    List<Cafe> findByStatusOrderByAtualizadoEmAsc(StatusCafe status);

    boolean existsBySlug(String slug);
}
