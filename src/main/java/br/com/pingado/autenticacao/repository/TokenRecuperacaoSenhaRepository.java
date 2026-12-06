package br.com.pingado.autenticacao.repository;

import br.com.pingado.autenticacao.entidade.TokenRecuperacaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Acesso aos tokens de recuperação de senha.
 */
public interface TokenRecuperacaoSenhaRepository extends JpaRepository<TokenRecuperacaoSenha, Long> {

    Optional<TokenRecuperacaoSenha> findByToken(String token);

    /** Invalida pedidos antigos quando o usuário pede um novo link. */
    @Modifying
    @Query("update TokenRecuperacaoSenha t set t.usado = true where t.usuario.id = :usuarioId and t.usado = false")
    void invalidarAnteriores(@Param("usuarioId") Long usuarioId);
}
