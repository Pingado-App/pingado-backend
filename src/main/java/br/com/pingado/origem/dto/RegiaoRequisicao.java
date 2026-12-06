package br.com.pingado.origem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados para cadastrar ou editar uma região produtora (admin).
 */
public record RegiaoRequisicao(
        @NotBlank(message = "O nome da região é obrigatório.")
        @Size(max = 100)
        String nome,

        @NotBlank(message = "O estado é obrigatório.")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "Informe a sigla do estado, ex.: PR.")
        String estado,

        @Size(max = 5000)
        String descricao,

        @Min(value = 0, message = "A altitude não pode ser negativa.")
        @Max(value = 3000, message = "Altitude acima do esperado para regiões cafeeiras.")
        Integer altitudeMedia
) {
}
