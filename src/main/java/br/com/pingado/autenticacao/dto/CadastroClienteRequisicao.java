package br.com.pingado.autenticacao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cadastro de um novo cliente.
 */
public record CadastroClienteRequisicao(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 160)
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter de 8 a 72 caracteres, com pelo menos uma letra e um número.")
        String senha,

        @Pattern(regexp = "^\\d{10,11}$", message = "Informe o telefone com DDD, só números (10 ou 11 dígitos).")
        String telefone
) {
}
