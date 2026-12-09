package br.com.pingado.avaliacao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Nota para um café de uma caixa recebida.
 *
 * @param pedidoId   pedido (caixa) em que o café veio
 * @param cafeId     café avaliado
 * @param nota       de 1 a 5 estrelas
 * @param comentario opcional
 */
public record AvaliarCafeRequisicao(
        @NotNull(message = "Informe o pedido.")
        Long pedidoId,

        @NotNull(message = "Informe o café.")
        Long cafeId,

        @NotNull(message = "Informe a nota.")
        @Min(value = 1, message = "A nota vai de 1 a 5.")
        @Max(value = 5, message = "A nota vai de 1 a 5.")
        Integer nota,

        @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.")
        String comentario
) {
}
