package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.origem.dto.FazendaResumo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Café em formato de card (catálogo, curadoria, vitrine).
 *
 * @param fotoCapa primeira foto do café (pode ser nula)
 * @param emEstoque indica se há pacotes disponíveis
 */
public record CafeResumo(
        Long id,
        String nome,
        String slug,
        String variedade,
        Processo processo,
        NivelTorra nivelTorra,
        BigDecimal pontuacaoSca,
        BigDecimal precoPacote,
        Integer pesoGramas,
        String fotoCapa,
        List<NotaSensorialResposta> notas,
        FazendaResumo fazenda,
        TipoCafe tipo,
        boolean emEstoque
) {
}
