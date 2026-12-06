package br.com.pingado.pagamento.evento;

import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;

/**
 * Publicado quando um pagamento é recusado. Os ouvintes cancelam o que dependia dele.
 */
public record PagamentoRecusadoEvento(Long pagamentoId, TipoReferenciaPagamento tipo, Long referenciaId) {
}
