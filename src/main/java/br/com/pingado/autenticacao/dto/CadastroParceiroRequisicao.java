package br.com.pingado.autenticacao.dto;

import br.com.pingado.origem.dto.FazendaRequisicao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cadastro de uma fazenda parceira: dados do responsável + dados da fazenda.
 * A parceria nasce PENDENTE até o admin aprovar (RN01).
 */
public record CadastroParceiroRequisicao(
        @NotBlank(message = "O nome do responsável é obrigatório.")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 160)
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter de 8 a 72 caracteres, com pelo menos uma letra e um número.")
        String senha,

        @NotBlank(message = "O telefone é obrigatório para parceiros.")
        @Pattern(regexp = "^\\d{10,11}$", message = "Informe o telefone com DDD, só números (10 ou 11 dígitos).")
        String telefone,

        @NotNull(message = "Informe os dados da fazenda.")
        @Valid
        FazendaRequisicao fazenda
) {
}
