package br.com.pingado.origem.dto;

import br.com.pingado.origem.entidade.StatusParceria;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Decisão do admin sobre uma parceria.
 *
 * @param status             novo status (ATIVA aprova, SUSPENSA suspende)
 * @param percentualComissao opcional; se informado, substitui a comissão da fazenda
 */
public record AlterarStatusParceriaRequisicao(
        @NotNull(message = "Informe o novo status da parceria.")
        StatusParceria status,

        @DecimalMin(value = "0.00", message = "A comissão não pode ser negativa.")
        @DecimalMax(value = "100.00", message = "A comissão não pode passar de 100%.")
        BigDecimal percentualComissao
) {
}
