package br.com.pingado.cafe.entidade;

import br.com.pingado.origem.entidade.Fazenda;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Um café do catálogo (sempre vendido em pacotes, por padrão de 250 g).
 *
 * <p>O <b>perfil sensorial</b> ({@link #docura}, {@link #acidez}, {@link #corpo}, de 1 a 5) é o que
 * o quiz "Descubra seu café" usa para recomendar cafés parecidos com o paladar do cliente.</p>
 */
@Entity
@Table(name = "cafe")
@Getter
@Setter
@NoArgsConstructor
public class Cafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 140)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fazenda_id", nullable = false)
    private Fazenda fazenda;

    /** Variedade botânica, ex.: Bourbon Amarelo, Catuaí Vermelho, Geisha. */
    @Column(nullable = false, length = 80)
    private String variedade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Processo processo;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_torra", nullable = false, length = 20)
    private NivelTorra nivelTorra;

    /** Pontuação na escala SCA. Café especial = 80 pontos ou mais. */
    @Column(name = "pontuacao_sca", precision = 4, scale = 1)
    private BigDecimal pontuacaoSca;

    /** Altitude do cultivo em metros. */
    private Integer altitude;

    /** Safra, ex.: "2025" ou "2025/2026". */
    @Column(length = 9)
    private String safra;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "preco_pacote", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoPacote;

    @Column(name = "peso_gramas", nullable = false)
    private Integer pesoGramas = 250;

    /** Quantidade de pacotes disponíveis. */
    @Column(nullable = false)
    private Integer estoque = 0;

    /** Perfil sensorial (1 a 5). */
    @Column(nullable = false)
    private Integer docura;

    @Column(nullable = false)
    private Integer acidez;

    @Column(nullable = false)
    private Integer corpo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCafe tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusCafe status;

    @Column(name = "motivo_reprovacao", length = 500)
    private String motivoReprovacao;

    /** {@code @BatchSize} carrega as notas de vários cafés de uma vez ao montar listas (evita N+1). */
    @ManyToMany
    @BatchSize(size = 50)
    @JoinTable(name = "cafe_nota_sensorial",
            joinColumns = @JoinColumn(name = "cafe_id"),
            inverseJoinColumns = @JoinColumn(name = "nota_sensorial_id"))
    private Set<NotaSensorial> notasSensoriais = new LinkedHashSet<>();

    /** URLs das fotos, na ordem em que devem aparecer (a primeira é a capa). */
    @ElementCollection
    @BatchSize(size = 50)
    @CollectionTable(name = "cafe_foto", joinColumns = @JoinColumn(name = "cafe_id"))
    @OrderColumn(name = "ordem")
    @Column(name = "url", nullable = false, length = 255)
    private List<String> fotos = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * Um café é vendável quando está aprovado e a fazenda está ativa.
     * Esta é a mesma regra usada pelo filtro do catálogo público.
     */
    public boolean isVisivelNoCatalogo() {
        return status == StatusCafe.APROVADO && fazenda.isAtiva();
    }
}
