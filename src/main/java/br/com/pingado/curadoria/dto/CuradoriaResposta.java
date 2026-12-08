package br.com.pingado.curadoria.dto;

import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.curadoria.entidade.StatusCuradoria;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Curadoria completa, com os cafés na ordem do curador.
 *
 * @param mesReferencia "AAAA-MM"
 * @param textoCurador  fala curta exibida entre aspas na home
 * @param autorFala     quem disse a fala (null = equipe do Pingado)
 */
public record CuradoriaResposta(
        Long id,
        String mesReferencia,
        String tema,
        String textoCurador,
        String autorFala,
        String imagemCapaUrl,
        StatusCuradoria status,
        LocalDateTime publicadaEm,
        List<CafeResumo> cafes
) {
}
