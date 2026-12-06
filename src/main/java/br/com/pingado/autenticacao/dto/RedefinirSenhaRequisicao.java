package br.com.pingado.autenticacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Nova senha + token recebido por e-mail.
 */
public record RedefinirSenhaRequisicao(
        @NotBlank(message = "Informe o token recebido por e-mail.")
        String token,

        @NotBlank(message = "Informe a nova senha.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter de 8 a 72 caracteres, com pelo menos uma letra e um número.")
        String novaSenha
) {
}
