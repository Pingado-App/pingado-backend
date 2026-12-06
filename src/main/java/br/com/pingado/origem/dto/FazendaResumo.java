package br.com.pingado.origem.dto;

/**
 * Versão curta da fazenda, usada em listas e dentro dos cafés.
 *
 * @param daCasa {@code true} se for fornecedora da marca Pingado; {@code false} se for parceira
 */
public record FazendaResumo(
        Long id,
        String nome,
        String slug,
        String cidade,
        String regiao,
        String estado,
        String fotoUrl,
        boolean daCasa
) {
}
