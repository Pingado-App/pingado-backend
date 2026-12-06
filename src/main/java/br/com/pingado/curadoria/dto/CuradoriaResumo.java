package br.com.pingado.curadoria.dto;

import br.com.pingado.curadoria.entidade.StatusCuradoria;

/**
 * Curadoria em formato de lista (histórico de curadorias).
 */
public record CuradoriaResumo(
        Long id,
        String mesReferencia,
        String tema,
        String imagemCapaUrl,
        int quantidadeCafes,
        StatusCuradoria status
) {
}
