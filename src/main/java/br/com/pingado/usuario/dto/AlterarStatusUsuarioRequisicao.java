package br.com.pingado.usuario.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Usada pelo admin para ativar ou desativar uma conta.
 */
public record AlterarStatusUsuarioRequisicao(
        @NotNull(message = "Informe se a conta deve ficar ativa.")
        Boolean ativo
) {
}
