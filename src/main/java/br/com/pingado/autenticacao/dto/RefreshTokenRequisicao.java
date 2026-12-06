package br.com.pingado.autenticacao.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Usada para renovar o access token e para fazer logout.
 */
public record RefreshTokenRequisicao(
        @NotBlank(message = "Informe o refresh token.")
        String refreshToken
) {
}
