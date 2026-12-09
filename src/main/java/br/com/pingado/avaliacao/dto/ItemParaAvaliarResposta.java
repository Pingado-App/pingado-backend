package br.com.pingado.avaliacao.dto;

import br.com.pingado.cafe.dto.CafeResumo;

/**
 * Um café da caixa recebida.
 *
 * @param quantidade quantos pacotes desse café vieram na caixa
 * @param nota       nota já dada pelo cliente (null = ainda não avaliou)
 */
public record ItemParaAvaliarResposta(
        CafeResumo cafe,
        int quantidade,
        Integer nota
) {
}
