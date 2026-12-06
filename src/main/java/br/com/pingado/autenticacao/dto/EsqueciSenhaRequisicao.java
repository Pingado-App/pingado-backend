package br.com.pingado.autenticacao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Pedido de link para redefinir a senha.
 */
public record EsqueciSenhaRequisicao(
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        String email
) {
}
