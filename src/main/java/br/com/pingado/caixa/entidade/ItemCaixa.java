package br.com.pingado.caixa.entidade;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.Moagem;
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

/**
 * Pacotes de um café, com uma moagem, dentro da caixa.
 * O mesmo café pode aparecer duas vezes se as moagens forem diferentes (ex.: 1 em grão e 1 para filtro).
 */
@Entity
@Table(name = "item_caixa")
@Getter
@Setter
@NoArgsConstructor
public class ItemCaixa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caixa_id", nullable = false)
    private Caixa caixa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cafe_id", nullable = false)
    private Cafe cafe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Moagem moagem;

    @Column(nullable = false)
    private Integer quantidade;
}
