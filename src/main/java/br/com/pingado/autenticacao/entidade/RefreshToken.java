package br.com.pingado.autenticacao.entidade;

import br.com.pingado.usuario.entidade.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Refresh token salvo no banco.
 *
 * <p><b>Por que salvar?</b> O access token (JWT) é curto e não fica no banco. O refresh token
 * vive por dias; guardá-lo permite <i>revogar</i> sessões (logout, troca de senha,
 * conta desativada), algo impossível só com JWT.</p>
 *
 * <p>Cada uso gera um token novo e revoga o anterior (rotação).</p>
 */
@Entity
@Table(name = "refresh_token")
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    @Column(nullable = false)
    private boolean revogado;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    /** Válido = não revogado e ainda dentro da validade. */
    public boolean isValido() {
        return !revogado && expiraEm.isAfter(LocalDateTime.now());
    }
}
