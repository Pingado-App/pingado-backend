package br.com.pingado.caixa.dto;

import br.com.pingado.cafe.entidade.Moagem;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Coloca pacotes de um café na caixa. Se o mesmo café com a mesma moagem já estiver lá,
 * a quantidade é somada.
 */
public record AdicionarItemCaixaRequisicao(
        @NotNull(message = "Informe o café.")
        Long cafeId,

        @NotNull(message = "Escolha a moagem.")
        Moagem moagem,

        @Min(value = 1, message = "Adicione pelo menos 1 pacote.")
        @Max(value = 6, message = "A caixa comporta no máximo 6 pacotes.")
        Integer quantidade
) {
}
