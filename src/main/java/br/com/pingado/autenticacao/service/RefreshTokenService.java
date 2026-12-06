package br.com.pingado.autenticacao.service;

import br.com.pingado.autenticacao.entidade.RefreshToken;
import br.com.pingado.autenticacao.repository.RefreshTokenRepository;
import br.com.pingado.compartilhado.config.PingadoProperties;
import br.com.pingado.compartilhado.excecao.TokenInvalidoException;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Ciclo de vida dos refresh tokens: criação, rotação e revogação.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final PingadoProperties propriedades;

    /** Cria um refresh token novo para o usuário. */
    @Transactional
    public RefreshToken criar(Usuario usuario) {
        RefreshToken refresh = new RefreshToken();
        refresh.setUsuario(usuario);
        refresh.setToken(UUID.randomUUID() + "." + UUID.randomUUID());
        refresh.setExpiraEm(LocalDateTime.now().plusDays(propriedades.jwt().expiracaoRefreshDias()));
        return repository.save(refresh);
    }

    /**
     * Valida o token recebido, revoga-o e devolve o dono. Quem chama gera um par novo (rotação):
     * assim, um refresh token roubado só funciona uma vez.
     *
     * @throws TokenInvalidoException se o token não existir, estiver revogado ou expirado
     */
    @Transactional
    public Usuario consumir(String token) {
        RefreshToken refresh = repository.findByToken(token)
                .filter(RefreshToken::isValido)
                .orElseThrow(() -> new TokenInvalidoException("Sessão expirada. Faça login novamente."));
        refresh.setRevogado(true);
        Usuario usuario = refresh.getUsuario();
        if (!usuario.isAtivo()) {
            throw new TokenInvalidoException("Esta conta está desativada.");
        }
        return usuario;
    }

    /** Revoga um token específico (logout). Token desconhecido é ignorado. */
    @Transactional
    public void revogar(String token) {
        repository.findByToken(token).ifPresent(r -> r.setRevogado(true));
    }

    /** Revoga todas as sessões do usuário (troca de senha, conta desativada). */
    @Transactional
    public void revogarTodos(Usuario usuario) {
        repository.revogarTodosDoUsuario(usuario.getId());
    }
}
