package br.com.pingado.origem.entidade;

import br.com.pingado.usuario.entidade.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fazenda produtora de café.
 *
 * <p>Pode ser de dois tipos:</p>
 * <ul>
 *     <li><b>Da casa</b> ({@code parceiro == null}): fornecedoras de onde o Pingado compra o café
 *         e vende com a própria marca. São gerenciadas pelo admin.</li>
 *     <li><b>Parceira</b> ({@code parceiro != null}): a fazenda tem um usuário com perfil PARCEIRO,
 *         que cadastra os próprios cafés. O Pingado fica com {@link #percentualComissao} de cada venda.</li>
 * </ul>
 */
@Entity
@Table(name = "fazenda")
@Getter
@Setter
@NoArgsConstructor
public class Fazenda {

    /** Comissão padrão do Pingado sobre vendas de cafés de parceiros (RN05). */
    public static final BigDecimal COMISSAO_PADRAO = new BigDecimal("20.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regiao_id", nullable = false)
    private Regiao regiao;

    @Column(nullable = false, length = 80)
    private String cidade;

    /** Nome de quem cultiva o café (família ou produtor responsável). */
    @Column(length = 120)
    private String produtor;

    /** A história da fazenda — é o coração do storytelling do Pingado. */
    @Column(columnDefinition = "TEXT")
    private String historia;

    @Column(name = "ano_fundacao")
    private Integer anoFundacao;

    @Column(name = "foto_url", length = 255)
    private String fotoUrl;

    /** Usuário parceiro dono da fazenda. Nulo para fazendas da casa. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parceiro_id", unique = true)
    private Usuario parceiro;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_parceria", nullable = false, length = 20)
    private StatusParceria statusParceria;

    /** Percentual (0 a 100) que o Pingado retém em cada venda de café desta fazenda. */
    @Column(name = "percentual_comissao", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualComissao = COMISSAO_PADRAO;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /** Fazenda da casa = não tem parceiro vinculado. */
    public boolean isDaCasa() {
        return parceiro == null;
    }

    public boolean isAtiva() {
        return statusParceria == StatusParceria.ATIVA;
    }
}
