package br.com.pingado.avaliacao.entidade;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.pedido.entidade.Pedido;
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
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Nota (1 a 5) que o cliente deu para um café de uma caixa que recebeu.
 * Uma por café em cada pedido; se o cliente avaliar de novo, a nota é atualizada.
 */
@Entity
@Table(name = "avaliacao_cafe")
@Getter
@Setter
@NoArgsConstructor
public class AvaliacaoCafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cafe_id", nullable = false)
    private Cafe cafe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false)
    private Integer nota;

    @Column(length = 500)
    private String comentario;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    public AvaliacaoCafe(Usuario cliente, Cafe cafe, Pedido pedido) {
        this.cliente = cliente;
        this.cafe = cafe;
        this.pedido = pedido;
    }
}
