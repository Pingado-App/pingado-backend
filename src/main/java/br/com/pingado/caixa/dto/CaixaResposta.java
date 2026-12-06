package br.com.pingado.caixa.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * A caixa do cliente com todos os números que a tela precisa (inclusive para a animação
 * de "faltam X pacotes para o próximo desconto").
 *
 * @param pacotesParaProximoDesconto 0 quando já está na faixa máxima
 * @param proximoPercentualDesconto  percentual da próxima faixa (nulo na faixa máxima)
 * @param faltaParaFreteGratis       quanto falta, em reais, para o frete grátis
 * @param podeFechar                 {@code true} com 2 a 6 pacotes e todos os itens disponíveis
 */
public record CaixaResposta(
        Long id,
        List<ItemCaixaResposta> itens,
        int totalPacotes,
        int minimoPacotes,
        int maximoPacotes,
        BigDecimal subtotal,
        BigDecimal percentualDesconto,
        BigDecimal desconto,
        BigDecimal frete,
        BigDecimal total,
        int pacotesParaProximoDesconto,
        BigDecimal proximoPercentualDesconto,
        BigDecimal freteGratisAPartirDe,
        BigDecimal faltaParaFreteGratis,
        boolean podeFechar
) {
}
