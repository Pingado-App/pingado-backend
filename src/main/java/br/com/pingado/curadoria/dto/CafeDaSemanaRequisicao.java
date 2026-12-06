package br.com.pingado.curadoria.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Definição do café da semana (admin).
 *
 * @param semanaInicio qualquer dia da semana desejada (é ajustado para a segunda-feira);
 *                     se vazio, usa a semana atual. Se a semana já tiver um café, ele é substituído.
 */
public record CafeDaSemanaRequisicao(
        @NotNull(message = "Informe o café.")
        Long cafeId,

        LocalDate semanaInicio,

        @Size(max = 500)
        String textoDestaque
) {
}
