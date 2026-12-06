package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.Processo;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cadastro/edição de café, usado pelo admin (cafés da casa) e pelo parceiro.
 *
 * @param fazendaId obrigatório só para o admin (fazenda da casa); o parceiro sempre usa a própria fazenda
 * @param pesoGramas opcional, padrão 250 g
 */
public record CafeRequisicao(
        Long fazendaId,

        @NotBlank(message = "O nome do café é obrigatório.")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "Informe a variedade (ex.: Bourbon Amarelo).")
        @Size(max = 80)
        String variedade,

        @NotNull(message = "Informe o processo.")
        Processo processo,

        @NotNull(message = "Informe o nível de torra.")
        NivelTorra nivelTorra,

        @DecimalMin(value = "80.0", message = "Café especial tem pontuação SCA de 80 ou mais.")
        @DecimalMax(value = "100.0", message = "A pontuação SCA vai até 100.")
        BigDecimal pontuacaoSca,

        @Min(value = 0) @Max(value = 3000)
        Integer altitude,

        @Pattern(regexp = "^\\d{4}(/\\d{4})?$", message = "Safra no formato 2025 ou 2025/2026.")
        String safra,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 5000)
        String descricao,

        @NotNull(message = "Informe o preço do pacote.")
        @Positive(message = "O preço deve ser maior que zero.")
        @DecimalMax(value = "9999.99")
        BigDecimal precoPacote,

        @Positive
        Integer pesoGramas,

        @NotNull(message = "Informe o estoque (pode ser zero).")
        @PositiveOrZero(message = "O estoque não pode ser negativo.")
        Integer estoque,

        @NotNull @Min(value = 1, message = "Doçura vai de 1 a 5.") @Max(value = 5, message = "Doçura vai de 1 a 5.")
        Integer docura,

        @NotNull @Min(value = 1, message = "Acidez vai de 1 a 5.") @Max(value = 5, message = "Acidez vai de 1 a 5.")
        Integer acidez,

        @NotNull @Min(value = 1, message = "Corpo vai de 1 a 5.") @Max(value = 5, message = "Corpo vai de 1 a 5.")
        Integer corpo,

        @NotEmpty(message = "Escolha pelo menos uma nota sensorial.")
        @Size(max = 6, message = "Escolha no máximo 6 notas sensoriais.")
        List<Long> notasSensoriaisIds,

        @Size(max = 6, message = "No máximo 6 fotos por café.")
        List<@NotBlank @Size(max = 255) String> fotos
) {
}
