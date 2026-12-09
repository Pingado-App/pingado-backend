package br.com.pingado.avaliacao.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Última caixa entregue ao cliente, com os cafés agrupados e as notas já dadas.
 *
 * @param quantidadePacotes total de pacotes da caixa
 */
public record CaixaParaAvaliarResposta(
        Long pedidoId,
        String numero,
        LocalDateTime entregueEm,
        int quantidadePacotes,
        List<ItemParaAvaliarResposta> itens
) {
}
