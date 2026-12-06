package br.com.pingado.assinatura.entidade;

import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.plano.entidade.Plano;
import br.com.pingado.usuario.entidade.Endereco;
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
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Assinatura da Curadoria: todo dia 5 o assinante recebe os cafés da curadoria do mês.
 */
@Entity
@Table(name = "assinatura")
@Getter
@Setter
@NoArgsConstructor
public class Assinatura {

    /** Dia do mês em que as assinaturas renovam (RN13). */
    public static final int DIA_RENOVACAO = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private Plano plano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Moagem moagem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "endereco_id", nullable = false)
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusAssinatura status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrigemAssinatura origem;

    /**
     * Valor de cada mês. Na compra = preço do plano; no presente = valor pago ÷ meses
     * (usado para registrar os pedidos e calcular a comissão dos parceiros).
     */
    @Column(name = "valor_mensal", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMensal;

    /** Próximo dia 5 em que a assinatura será processada. */
    @Column(name = "proxima_renovacao", nullable = false)
    private LocalDate proximaRenovacao;

    @Column(name = "pular_proximo_mes", nullable = false)
    private boolean pularProximoMes;

    /** Data (dia 5) em que uma assinatura pausada volta a ficar ativa. */
    @Column(name = "pausada_ate")
    private LocalDate pausadaAte;

    /** Só para presente: meses que ainda faltam entregar. */
    @Column(name = "meses_restantes")
    private Integer mesesRestantes;

    @CreationTimestamp
    @Column(name = "criada_em", nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @Column(name = "cancelada_em")
    private LocalDateTime canceladaEm;

    public boolean isDePresente() {
        return origem == OrigemAssinatura.PRESENTE;
    }

    /** Ativa ou pausada = ainda "em vigor". */
    public boolean isEmVigor() {
        return status == StatusAssinatura.ATIVA || status == StatusAssinatura.PAUSADA;
    }

    /** Primeiro dia 5 depois de {@code data}: é sempre o dia 5 do mês seguinte. */
    public static LocalDate proximoDiaDeRenovacaoApos(LocalDate data) {
        return data.plusMonths(1).withDayOfMonth(DIA_RENOVACAO);
    }
}
