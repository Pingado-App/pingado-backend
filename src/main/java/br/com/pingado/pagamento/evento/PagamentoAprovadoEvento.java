package br.com.pingado.pagamento.evento;

import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;

/**
 * Publicado quando um pagamento é aprovado.
 *
 * <p><b>Por que evento?</b> O domínio de pagamento não precisa conhecer pedidos nem presentes.
 * Ele só avisa "o pagamento X foi aprovado", e quem se interessa (pedido, presente...) reage.
 * Isso evita dependência circular entre os services e deixa fácil plugar o destaque na fase 4.</p>
 *
 * <p>Os ouvintes rodam de forma síncrona, na mesma transação: se um deles falhar
 * (ex.: estoque acabou), a aprovação inteira é desfeita.</p>
 */
public record PagamentoAprovadoEvento(Long pagamentoId, TipoReferenciaPagamento tipo, Long referenciaId) {
}
