package br.com.pingado.curadoria.dto;

import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.curadoria.entidade.StatusCuradoria;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Curadoria completa, com os cafés na ordem do curador.
 *
 * @param mesReferencia "AAAA-MM"
 */
public record CuradoriaResposta(
        Long id,
        String mesReferencia,
        String tema,
        String textoCurador,
        String imagemCapaUrl,
        StatusCuradoria status,
        LocalDateTime publicadaEm,
        List<CafeResumo> cafes
) {
}
