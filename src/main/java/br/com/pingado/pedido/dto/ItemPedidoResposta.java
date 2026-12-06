package br.com.pingado.pedido.dto;

import br.com.pingado.cafe.entidade.Moagem;

import java.math.BigDecimal;

/**
 * Item do pedido.
 */
public record ItemPedidoResposta(
        Long cafeId,
        String nomeCafe,
        String slugCafe,
        String fotoCapa,
        Moagem moagem,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
}
