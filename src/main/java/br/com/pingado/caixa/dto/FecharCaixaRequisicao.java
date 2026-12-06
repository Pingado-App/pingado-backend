package br.com.pingado.caixa.dto;

import br.com.pingado.pagamento.entidade.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

/**
 * Fechamento da caixa: endereço de entrega e forma de pagamento.
 */
public record FecharCaixaRequisicao(
        @NotNull(message = "Escolha o endereço de entrega.")
        Long enderecoId,

        @NotNull(message = "Escolha a forma de pagamento.")
        MetodoPagamento metodoPagamento
) {
}
