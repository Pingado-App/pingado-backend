package br.com.pingado.curadoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Montagem/edição de uma curadoria (admin).
 *
 * <p>Enquanto for rascunho, pode ter de 0 a 4 cafés; para publicar, precisa de 2 a 4 (RN07).</p>
 *
 * @param mesReferencia mês no formato "AAAA-MM", ex.: "2026-12"
 * @param textoCurador  fala curta (até 140 caracteres), exibida entre aspas na home
 * @param autorFala     quem disse a fala, ex.: "Seu Ademir, Sítio Pico da Bandeira" (opcional)
 * @param cafesIds      cafés na ordem em que devem aparecer
 */
public record CuradoriaRequisicao(
        @NotBlank(message = "Informe o mês de referência.")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Mês no formato AAAA-MM, ex.: 2026-12.")
        String mesReferencia,

        @NotBlank(message = "Informe o tema da curadoria.")
        @Size(max = 120)
        String tema,

        @NotBlank(message = "Escreva a fala da curadoria.")
        @Size(max = 140, message = "A fala deve ter no máximo 140 caracteres (cerca de 3 linhas na home).")
        String textoCurador,

        @Size(max = 80, message = "O autor da fala deve ter no máximo 80 caracteres.")
        String autorFala,

        @Size(max = 255)
        String imagemCapaUrl,

        @NotNull(message = "Informe a lista de cafés (pode ser vazia no rascunho).")
        @Size(max = 4, message = "Uma curadoria tem no máximo 4 cafés.")
        List<Long> cafesIds
) {
}
