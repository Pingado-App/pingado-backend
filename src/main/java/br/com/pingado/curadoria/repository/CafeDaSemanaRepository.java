package br.com.pingado.curadoria.repository;

import br.com.pingado.curadoria.entidade.CafeDaSemana;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos destaques semanais.
 */
public interface CafeDaSemanaRepository extends JpaRepository<CafeDaSemana, Long> {

    /** Destaque vigente: o de início mais recente que já começou. */
    @EntityGraph(attributePaths = {"cafe", "cafe.fazenda", "cafe.fazenda.regiao"})
    Optional<CafeDaSemana> findFirstBySemanaInicioLessThanEqualOrderBySemanaInicioDesc(LocalDate data);

    Optional<CafeDaSemana> findBySemanaInicio(LocalDate semanaInicio);

    @EntityGraph(attributePaths = {"cafe", "cafe.fazenda", "cafe.fazenda.regiao"})
    List<CafeDaSemana> findTop12ByOrderBySemanaInicioDesc();
}
