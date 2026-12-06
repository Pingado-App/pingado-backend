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

/**
 * Café dentro de uma curadoria, com a posição em que aparece.
 *
 * <p>A ordem importa: na fase de assinaturas, os pacotes do plano são distribuídos seguindo
 * esta ordem (RN14).</p>
 */
@Entity
@Table(name = "curadoria_cafe")
@Getter
@Setter
@NoArgsConstructor
public class CuradoriaCafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curadoria_id", nullable = false)
    private Curadoria curadoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cafe_id", nullable = false)
    private Cafe cafe;

    @Column(nullable = false)
    private Integer ordem;

    public CuradoriaCafe(Curadoria curadoria, Cafe cafe, Integer ordem) {
        this.curadoria = curadoria;
        this.cafe = cafe;
        this.ordem = ordem;
    }
}
