package br.com.pingado.origem.dto;

/**
 * Região produtora devolvida pela API.
 */
public record RegiaoResposta(
        Long id,
        String nome,
        String estado,
        String descricao,
        Integer altitudeMedia
) {
}
