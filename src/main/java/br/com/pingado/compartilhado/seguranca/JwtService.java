package br.com.pingado.compartilhado.seguranca;

import br.com.pingado.compartilhado.config.PingadoProperties;
import br.com.pingado.usuario.entidade.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * Gera e valida os access tokens (JWT) do Pingado.
 *
 * <p>O token carrega: {@code sub} = e-mail do usuário, {@code id}, {@code nome} e {@code perfil}.
 * O front pode decodificar o payload para mostrar o nome e decidir o menu sem chamar a API.</p>
 */
@Service
public class JwtService {

    private static final String EMISSOR = "pingado-api";

    private final SecretKey chave;
    private final Duration validade;

    public JwtService(PingadoProperties propriedades) {
        String segredo = propriedades.jwt().segredo();
        if (segredo == null || segredo.length() < 32) {
            throw new IllegalStateException(
                    "Defina PINGADO_JWT_SEGREDO com pelo menos 32 caracteres para assinar os tokens.");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validade = Duration.ofMinutes(propriedades.jwt().expiracaoAcessoMinutos());
    }

    /**
     * Gera um access token para o usuário.
     *
     * @return token JWT assinado (HS256)
     */
    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .issuer(EMISSOR)
                .subject(usuario.getEmail())
                .claim("id", usuario.getId())
                .claim("nome", usuario.getNome())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(validade)))
                .signWith(chave)
                .compact();
    }

    /**
     * Valida assinatura, emissor e validade e devolve o e-mail do dono do token.
     *
     * @return e-mail, ou vazio se o token for inválido ou expirado
     */
    public Optional<String> extrairEmailSeValido(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(chave)
                    .requireIssuer(EMISSOR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Validade do access token em segundos (devolvida ao front no login). */
    public long getValidadeEmSegundos() {
        return validade.toSeconds();
    }
}
