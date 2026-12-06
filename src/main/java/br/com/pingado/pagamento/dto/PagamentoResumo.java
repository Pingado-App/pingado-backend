package br.com.pingado.pagamento.dto;

import br.com.pingado.pagamento.entidade.MetodoPagamento;
import br.com.pingado.pagamento.entidade.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pagamento resumido, embutido nas respostas de pedido e presente. O front usa o {@code id}
 * para chamar {@code POST /api/v1/pagamentos/{id}/simular}.
 */
public record PagamentoResumo(
        Long id,
        BigDecimal valor,
        MetodoPagamento metodo,
        StatusPagamento status,
        LocalDateTime pagoEm
) {
}
