package br.com.pingado.cafe.repository;

import br.com.pingado.cafe.dto.FiltroCafe;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.NotaSensorial;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.origem.entidade.StatusParceria;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Monta a consulta dinâmica do catálogo com a Criteria API.
 *
 * <p>Cada filtro informado vira uma condição ({@link Predicate}); filtros vazios são ignorados.
 * Assim um único endpoint atende qualquer combinação de filtros do front.</p>
 */
public final class CafeSpecifications {

    private CafeSpecifications() {
    }

    /**
     * Regra do catálogo público (RN02): café APROVADO e fazenda ATIVA.
     */
    public static Specification<Cafe> visivelNoCatalogo() {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), StatusCafe.APROVADO),
                cb.equal(root.get("fazenda").get("statusParceria"), StatusParceria.ATIVA));
    }

    /**
     * Aplica os filtros escolhidos pelo usuário.
     */
    public static Specification<Cafe> comFiltros(FiltroCafe filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (filtro == null) {
                return cb.conjunction();
            }

            if (StringUtils.hasText(filtro.busca())) {
                String termo = "%" + filtro.busca().trim().toLowerCase(Locale.ROOT) + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(root.get("nome")), termo),
                        cb.like(cb.lower(root.get("variedade")), termo),
                        cb.like(cb.lower(root.get("descricao")), termo)));
            }
            if (filtro.processo() != null) {
                condicoes.add(cb.equal(root.get("processo"), filtro.processo()));
            }
            if (filtro.torra() != null) {
                condicoes.add(cb.equal(root.get("nivelTorra"), filtro.torra()));
            }
            if (filtro.tipo() != null) {
                condicoes.add(cb.equal(root.get("tipo"), filtro.tipo()));
            }
            if (filtro.status() != null) {
                condicoes.add(cb.equal(root.get("status"), filtro.status()));
            }
            if (filtro.fazendaId() != null) {
                condicoes.add(cb.equal(root.get("fazenda").get("id"), filtro.fazendaId()));
            }
            if (filtro.regiaoId() != null) {
                condicoes.add(cb.equal(root.get("fazenda").get("regiao").get("id"), filtro.regiaoId()));
            }
            if (filtro.precoMin() != null) {
                condicoes.add(cb.greaterThanOrEqualTo(root.get("precoPacote"), filtro.precoMin()));
            }
            if (filtro.precoMax() != null) {
                condicoes.add(cb.lessThanOrEqualTo(root.get("precoPacote"), filtro.precoMax()));
            }
            if (filtro.notas() != null && !filtro.notas().isEmpty()) {
                // Subconsulta: "o id do café está entre os cafés que têm alguma dessas notas".
                // Usar subconsulta (em vez de join direto) evita linhas duplicadas e mantém a paginação correta.
                Subquery<Long> sub = query.subquery(Long.class);
                Root<Cafe> cafeSub = sub.from(Cafe.class);
                Join<Cafe, NotaSensorial> nota = cafeSub.join("notasSensoriais");
                sub.select(cafeSub.get("id")).where(nota.get("id").in(filtro.notas()));
                condicoes.add(root.get("id").in(sub));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }
}
