package br.com.pingado.caixa.dto;

import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.cafe.entidade.Moagem;

import java.math.BigDecimal;

/**
 * Item da caixa com o preço atual do café.
 *
 * @param disponivel {@code false} se o café saiu do catálogo ou não tem mais estoque suficiente
 *                   (o front pode destacar o item e pedir para o cliente trocar)
 */
public record ItemCaixaResposta(
        Long id,
        CafeResumo cafe,
        Moagem moagem,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal,
        boolean disponivel
) {
}
