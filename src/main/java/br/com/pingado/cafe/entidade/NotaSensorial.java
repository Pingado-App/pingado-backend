package br.com.pingado.cafe.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Nota sensorial: um sabor ou aroma percebido no café (ex.: "chocolate", "frutas amarelas").
 * Não é ingrediente: vem do próprio grão, da região e do processo.
 */
@Entity
@Table(name = "nota_sensorial")
@Getter
@Setter
@NoArgsConstructor
public class NotaSensorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaNota categoria;
}
