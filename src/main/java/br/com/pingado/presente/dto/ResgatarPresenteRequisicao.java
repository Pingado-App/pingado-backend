package br.com.pingado.presente.dto;

import br.com.pingado.cafe.entidade.Moagem;
import jakarta.validation.constraints.NotNull;

/**
 * Resgate do presente: quem ganhou escolhe a moagem e o endereço (RN25).
 */
public record ResgatarPresenteRequisicao(
        @NotNull(message = "Escolha a moagem.")
        Moagem moagem,

        @NotNull(message = "Escolha o endereço de entrega.")
        Long enderecoId
) {
}
