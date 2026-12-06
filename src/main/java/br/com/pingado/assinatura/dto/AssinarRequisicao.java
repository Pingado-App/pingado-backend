package br.com.pingado.assinatura.dto;

import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.pagamento.entidade.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

/**
 * Adesão à Assinatura da Curadoria.
 */
public record AssinarRequisicao(
        @NotNull(message = "Escolha um plano.")
        Long planoId,

        @NotNull(message = "Escolha a moagem.")
        Moagem moagem,

        @NotNull(message = "Escolha o endereço de entrega.")
        Long enderecoId,

        @NotNull(message = "Escolha a forma de pagamento.")
        MetodoPagamento metodoPagamento
) {
}
