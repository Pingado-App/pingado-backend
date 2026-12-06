package br.com.pingado.presente.dto;

import br.com.pingado.pagamento.entidade.MetodoPagamento;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Compra de uma assinatura de presente.
 *
 * @param meses 3, 6 ou 12 (o de 12 tem 10% de desconto)
 */
public record PresenteRequisicao(
        @NotNull(message = "Escolha o plano do presente.")
        Long planoId,

        @NotNull(message = "Escolha a duração: 3, 6 ou 12 meses.")
        Integer meses,

        @NotBlank(message = "Informe o nome de quem vai ganhar.")
        @Size(max = 120)
        String nomePresenteado,

        @NotBlank(message = "Informe o e-mail de quem vai ganhar.")
        @Email(message = "E-mail inválido.")
        @Size(max = 160)
        String emailPresenteado,

        @Size(max = 500, message = "A mensagem pode ter até 500 caracteres.")
        String mensagem,

        @NotNull(message = "Escolha a forma de pagamento.")
        MetodoPagamento metodoPagamento
) {
}
