package br.com.pingado.curadoria.dto;

import br.com.pingado.cafe.dto.CafeResumo;

import java.time.LocalDate;

/**
 * Café da semana para a home.
 */
public record CafeDaSemanaResposta(
        Long id,
        LocalDate semanaInicio,
        String textoDestaque,
        CafeResumo cafe
) {
}
