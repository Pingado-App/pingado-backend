package br.com.pingado.origem.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Região produtora de café (ex.: Sul de Minas, Norte do Paraná, Cerrado Mineiro).
 *
 * <p>A região influencia o sabor: clima, solo e altitude mudam o resultado na xícara.
 * Por isso ela aparece no catálogo como filtro e no texto de origem de cada café.</p>
 */
@Entity
@Table(name = "regiao")
@Getter
@Setter
@NoArgsConstructor
public class Regiao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    /** Sigla do estado (UF). */
    @Column(nullable = false, length = 2)
    private String estado;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    /** Altitude média em metros. */
    @Column(name = "altitude_media")
    private Integer altitudeMedia;
}
