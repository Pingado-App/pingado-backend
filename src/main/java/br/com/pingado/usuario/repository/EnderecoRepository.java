package br.com.pingado.usuario.repository;

import br.com.pingado.usuario.entidade.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados de {@link Endereco}. Todas as buscas são filtradas pelo dono,
 * para que um usuário nunca enxergue o endereço de outro.
 */
public interface EnderecoRepository extends JpaRepository<Endereco, Long> {

    List<Endereco> findByUsuarioIdOrderByPrincipalDescIdAsc(Long usuarioId);

    Optional<Endereco> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByUsuarioId(Long usuarioId);

    Optional<Endereco> findFirstByUsuarioIdOrderByIdAsc(Long usuarioId);

    /**
     * Remove a marcação de principal de todos os endereços do usuário.
     * {@code flushAutomatically} grava alterações pendentes antes do update em massa e
     * {@code clearAutomatically} limpa o contexto depois, evitando entidades com valor desatualizado.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Endereco e set e.principal = false where e.usuario.id = :usuarioId")
    void desmarcarPrincipais(@Param("usuarioId") Long usuarioId);
}
