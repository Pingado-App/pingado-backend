package br.com.pingado.origem.repository;

import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.StatusParceria;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Acesso às fazendas. Os {@link EntityGraph} carregam região e parceiro na mesma consulta,
 * evitando o problema de N+1 consultas ao montar listas.
 */
public interface FazendaRepository extends JpaRepository<Fazenda, Long> {

    @EntityGraph(attributePaths = {"regiao", "parceiro"})
    List<Fazenda> findByStatusParceriaOrderByNomeAsc(StatusParceria status);

    @EntityGraph(attributePaths = {"regiao", "parceiro"})
    List<Fazenda> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = {"regiao", "parceiro"})
    Optional<Fazenda> findBySlug(String slug);

    @EntityGraph(attributePaths = {"regiao", "parceiro"})
    Optional<Fazenda> findByParceiroId(Long parceiroId);

    boolean existsBySlug(String slug);

    boolean existsByRegiaoId(Long regiaoId);
}
