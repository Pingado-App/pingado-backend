package br.com.pingado.usuario.repository;

import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Acesso aos dados de {@link Usuario}.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPerfil(Perfil perfil);

    /** Usado para avisar todos os admins (ex.: renovação parada por falta de curadoria). */
    java.util.List<Usuario> findByPerfilAndAtivoTrue(Perfil perfil);

    /**
     * Busca paginada para o painel do admin. Os dois filtros são opcionais.
     *
     * @param perfil filtra por perfil (null = todos)
     * @param busca  trecho do nome ou e-mail (null = sem filtro)
     */
    @Query("""
            select u from Usuario u
            where (:perfil is null or u.perfil = :perfil)
              and (:busca is null
                   or lower(u.nome) like lower(concat('%', :busca, '%'))
                   or lower(u.email) like lower(concat('%', :busca, '%')))
            """)
    Page<Usuario> buscar(@Param("perfil") Perfil perfil, @Param("busca") String busca, Pageable pageable);
}
