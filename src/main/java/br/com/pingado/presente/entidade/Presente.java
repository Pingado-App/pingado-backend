package br.com.pingado.presente.entidade;

import br.com.pingado.plano.entidade.Plano;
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
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Assinatura de presente: alguém paga 3, 6 ou 12 meses da curadoria para outra pessoa.
 * Quem ganha recebe um código por e-mail e resgata na própria conta (RN23 a RN26).
 */
@Entity
@Table(name = "presente")
@Getter
@Setter
@NoArgsConstructor
public class Presente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comprador_id", nullable = false)
    private Usuario comprador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private Plano plano;

    @Column(nullable = false)
    private Integer meses;

    @Column(name = "nome_presenteado", nullable = false, length = 120)
    private String nomePresenteado;

    @Column(name = "email_presenteado", nullable = false, length = 160)
    private String emailPresenteado;

    @Column(length = 500)
    private String mensagem;

    /** Código de resgate, ex.: PING-7KQ2-M9XA. */
    @Column(nullable = false, unique = true, length = 14)
    private String codigo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPresente status;

    /** Último dia para resgatar (6 meses após o pagamento, RN24). */
    @Column(name = "validade_resgate")
    private LocalDate validadeResgate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resgatado_por_id")
    private Usuario resgatadoPor;

    @Column(name = "resgatado_em")
    private LocalDateTime resgatadoEm;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
}
