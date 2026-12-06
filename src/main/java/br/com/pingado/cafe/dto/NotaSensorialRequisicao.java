package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.CategoriaNota;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Cadastro de uma nova nota sensorial (admin).
 */
public record NotaSensorialRequisicao(
        @NotBlank(message = "O nome da nota é obrigatório.")
        @Size(max = 60)
        String nome,

        @NotNull(message = "Informe a categoria da nota.")
        CategoriaNota categoria
) {
}
