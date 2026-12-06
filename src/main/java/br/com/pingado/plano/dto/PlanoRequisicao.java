package br.com.pingado.plano.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Cadastro/edição de plano (admin).
 */
public record PlanoRequisicao(
        @NotBlank(message = "O nome do plano é obrigatório.")
        @Size(max = 60)
        String nome,

        @NotNull(message = "Informe quantos pacotes o plano entrega por mês.")
        @Min(value = 1, message = "O plano precisa ter pelo menos 1 pacote.")
        @Max(value = 6, message = "O plano pode ter no máximo 6 pacotes.")
        Integer quantidadePacotes,

        @NotNull(message = "Informe o preço mensal.")
        @Positive(message = "O preço deve ser maior que zero.")
        @DecimalMax(value = "9999.99")
        BigDecimal precoMensal,

        @Size(max = 500)
        String descricao,

        @NotNull(message = "Informe se o plano está ativo.")
        Boolean ativo
) {
}
