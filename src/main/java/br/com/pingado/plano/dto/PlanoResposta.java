package br.com.pingado.plano.dto;

import java.math.BigDecimal;

/**
 * Plano devolvido pela API.
 *
 * @param precoPorPacote preço mensal dividido pela quantidade de pacotes (ajuda o cliente a comparar)
 */
public record PlanoResposta(
        Long id,
        String nome,
        Integer quantidadePacotes,
        BigDecimal precoMensal,
        BigDecimal precoPorPacote,
        String descricao,
        boolean ativo
) {
}
