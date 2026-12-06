package br.com.pingado.pedido.dto;

import br.com.pingado.pedido.entidade.StatusPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Avanço do pedido na operação (admin).
 *
 * @param codigoRastreio obrigatório ao marcar ENVIADO (RN28)
 * @param motivo         recomendado ao CANCELAR
 */
public record AtualizarStatusPedidoRequisicao(
        @NotNull(message = "Informe o novo status.")
        StatusPedido status,

        @Size(max = 40)
        String codigoRastreio,

        @Size(max = 300)
        String motivo
) {
}
