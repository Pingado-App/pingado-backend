package br.com.pingado.curadoria.entidade;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Curadoria mensal: a seleção editorial do Pingado para o mês.
 *
 * <p>É o que os assinantes recebem na caixa. Tem um tema, o texto do curador e de 2 a 4 cafés
 * (da casa ou de parceiros, escolhidos por mérito — lugar na curadoria não se compra).</p>
 */
@Entity
@Table(name = "curadoria")
@Getter
@Setter
@NoArgsConstructor
public class Curadoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mês de referência, salvo como "AAAA-MM". Só existe uma curadoria por mês (RN07). */
    @Column(name = "mes_referencia", nullable = false, unique = true, length = 7)
    private YearMonth mesReferencia;

    @Column(nullable = false, length = 120)
    private String tema;

    /** Fala curta exibida entre aspas na home (de alguém da equipe, de um produtor...). */
    @Column(name = "texto_curador", nullable = false, columnDefinition = "TEXT")
    private String textoCurador;

    /** Quem disse a fala, ex.: "Seu Ademir, Sítio Pico da Bandeira". Vazio = "Equipe Pingado". */
    @Column(name = "autor_fala", length = 80)
    private String autorFala;

    @Column(name = "imagem_capa_url", length = 255)
    private String imagemCapaUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCuradoria status = StatusCuradoria.RASCUNHO;

    @Column(name = "publicada_em")
    private LocalDateTime publicadaEm;

    /** Cafés na ordem definida pelo curador. {@code orphanRemoval} apaga itens retirados da lista. */
    @OneToMany(mappedBy = "curadoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<CuradoriaCafe> cafes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    public boolean isPublicada() {
        return status == StatusCuradoria.PUBLICADA;
    }
}
