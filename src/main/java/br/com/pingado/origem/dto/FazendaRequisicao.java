package br.com.pingado.origem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados de uma fazenda. Usado pelo admin (fazendas da casa) e pelo parceiro (a própria fazenda).
 * Status da parceria e comissão não entram aqui: só o admin altera, por um endpoint próprio.
 */
public record FazendaRequisicao(
        @NotBlank(message = "O nome da fazenda é obrigatório.")
        @Size(max = 120)
        String nome,

        @NotNull(message = "Informe a região da fazenda.")
        Long regiaoId,

        @NotBlank(message = "A cidade é obrigatória.")
        @Size(max = 80)
        String cidade,

        @Size(max = 120)
        String produtor,

        @Size(max = 10000, message = "A história deve ter no máximo 10.000 caracteres.")
        String historia,

        @Min(value = 1700, message = "Ano de fundação inválido.")
        @Max(value = 2100, message = "Ano de fundação inválido.")
        Integer anoFundacao,

        @Size(max = 255)
        String fotoUrl
) {
}
