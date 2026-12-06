package br.com.pingado.caixa.dto;

import br.com.pingado.cafe.entidade.Moagem;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Muda a quantidade e/ou a moagem de um item da caixa.
 */
public record AlterarItemCaixaRequisicao(
        @NotNull(message = "Informe a quantidade.")
        @Min(value = 1, message = "Para tirar o café da caixa, use a remoção do item.")
        @Max(value = 6, message = "A caixa comporta no máximo 6 pacotes.")
        Integer quantidade,

        Moagem moagem
) {
}
