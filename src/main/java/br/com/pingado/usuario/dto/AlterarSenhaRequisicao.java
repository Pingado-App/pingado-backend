package br.com.pingado.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Troca de senha estando logado: exige a senha atual por segurança.
 */
public record AlterarSenhaRequisicao(
        @NotBlank(message = "Informe a senha atual.")
        String senhaAtual,

        @NotBlank(message = "Informe a nova senha.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "A senha deve ter de 8 a 72 caracteres, com pelo menos uma letra e um número.")
        String novaSenha
) {
}
