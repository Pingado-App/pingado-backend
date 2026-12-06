package br.com.pingado.assinatura.dto;

import java.time.LocalDate;

/**
 * Resumo de uma rodada de renovação (útil para o admin conferir o que aconteceu no dia 5).
 *
 * @param curadoriaEncontrada {@code false} = RN17: nada foi gerado e os admins foram avisados
 */
public record ResultadoRenovacao(
        LocalDate data,
        String mes,
        boolean curadoriaEncontrada,
        int assinaturasAnalisadas,
        int pedidosGerados,
        int puladas,
        int emPausa,
        int reativadas,
        int encerradas,
        int falhas
) {
}
