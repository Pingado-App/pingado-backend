package br.com.pingado.assinatura.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Pausa de 1 a 3 meses (RN15). Depois disso, a assinatura volta sozinha.
 */
public record PausarAssinaturaRequisicao(
        @NotNull(message = "Informe por quantos meses quer pausar.")
        @Min(value = 1, message = "A pausa mínima é de 1 mês.")
        @Max(value = 3, message = "A pausa máxima é de 3 meses.")
        Integer meses
) {
}
