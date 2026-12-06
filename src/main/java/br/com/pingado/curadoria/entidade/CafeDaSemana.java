package br.com.pingado.curadoria.entidade;

import br.com.pingado.cafe.entidade.Cafe;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Destaque editorial da home: um café escolhido pelo Pingado para a semana.
 * A semana sempre começa na segunda-feira, e há no máximo um café por semana.
 */
@Entity
@Table(name = "cafe_da_semana")
@Getter
@Setter
@NoArgsConstructor
public class CafeDaSemana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cafe_id", nullable = false)
    private Cafe cafe;

    /** Segunda-feira da semana do destaque. */
    @Column(name = "semana_inicio", nullable = false, unique = true)
    private LocalDate semanaInicio;

    @Column(name = "texto_destaque", length = 500)
    private String textoDestaque;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
}
