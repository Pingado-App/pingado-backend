package br.com.pingado.assinatura.dto;

import br.com.pingado.pedido.dto.PedidoResposta;

/**
 * Resposta da adesão: a assinatura (aguardando pagamento) e o primeiro pedido, com o pagamento
 * a ser simulado em {@code primeiroPedido.pagamento.id}.
 */
public record AssinaturaCriadaResposta(AssinaturaResposta assinatura, PedidoResposta primeiroPedido) {
}
