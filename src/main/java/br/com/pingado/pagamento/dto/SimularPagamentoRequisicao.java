package br.com.pingado.pagamento.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Resultado desejado na simulação do pagamento.
 */
public record SimularPagamentoRequisicao(
        @NotNull(message = "Informe o resultado: APROVADO ou RECUSADO.")
        Resultado resultado
) {

    public enum Resultado {
        APROVADO,
        RECUSADO
    }
}
