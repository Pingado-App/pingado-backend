package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filtros do catálogo, recebidos pela query string. Todos são opcionais.
 *
 * <p>Exemplo: {@code GET /api/v1/cafes?processo=NATURAL&notas=1&notas=4&precoMax=80&sort=precoPacote,asc}</p>
 *
 * @param busca     trecho do nome, variedade ou descrição
 * @param processo  processo pós-colheita
 * @param torra     nível de torra
 * @param notas     ids de notas sensoriais (o café precisa ter pelo menos uma delas)
 * @param regiaoId  região produtora
 * @param fazendaId fazenda
 * @param tipo      CASA ou PARCEIRO
 * @param precoMin  preço mínimo do pacote
 * @param precoMax  preço máximo do pacote
 * @param status    só vale na listagem do admin; no catálogo público é sempre APROVADO
 */
public record FiltroCafe(
        String busca,
        Processo processo,
        NivelTorra torra,
        List<Long> notas,
        Long regiaoId,
        Long fazendaId,
        TipoCafe tipo,
        BigDecimal precoMin,
        BigDecimal precoMax,
        StatusCafe status
) {
}
