package br.com.pingado.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados que o próprio usuário pode alterar no perfil. O e-mail não muda por aqui,
 * pois é o login da conta.
 */
public record AtualizarUsuarioRequisicao(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
        String nome,

        @Pattern(regexp = "^\\d{10,11}$", message = "Informe o telefone com DDD, só números (10 ou 11 dígitos).")
        String telefone
) {
}
