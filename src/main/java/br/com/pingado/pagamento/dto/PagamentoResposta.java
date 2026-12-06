package br.com.pingado.pagamento.dto;

import br.com.pingado.pagamento.entidade.MetodoPagamento;
import br.com.pingado.pagamento.entidade.StatusPagamento;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pagamento completo.
 *
 * @param tipoReferencia PEDIDO ou PRESENTE
 * @param referenciaId   id do pedido ou do presente pago
 */
public record PagamentoResposta(
        Long id,
        TipoReferenciaPagamento tipoReferencia,
        Long referenciaId,
        BigDecimal valor,
        MetodoPagamento metodo,
        StatusPagamento status,
        LocalDateTime criadoEm,
        LocalDateTime pagoEm
) {
}
