package br.com.pingado.avaliacao.dto;

/**
 * Avaliação salva.
 */
public record AvaliacaoResposta(
        Long id,
        Long pedidoId,
        Long cafeId,
        Integer nota,
        String comentario
) {
}
