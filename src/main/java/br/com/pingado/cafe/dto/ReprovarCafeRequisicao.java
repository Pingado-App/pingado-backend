package br.com.pingado.cafe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Reprovação de café: o motivo é obrigatório (RN04) e vai no e-mail para o parceiro.
 */
public record ReprovarCafeRequisicao(
        @NotBlank(message = "Explique o motivo da reprovação para o parceiro.")
        @Size(max = 500)
        String motivo
) {
}
