package br.com.pingado.cafe.dto;

import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.origem.dto.FazendaResumo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Detalhe completo do café.
 *
 * <p>{@code estoque}, {@code status}, {@code motivoReprovacao}, {@code criadoEm} e {@code atualizadoEm}
 * só vêm preenchidos nas visões de gestão (admin e parceiro); no site ficam fora do JSON.</p>
 */
public record CafeResposta(
        Long id,
        String nome,
        String slug,
        String variedade,
        Processo processo,
        NivelTorra nivelTorra,
        BigDecimal pontuacaoSca,
        Integer altitude,
        String safra,
        String descricao,
        BigDecimal precoPacote,
        Integer pesoGramas,
        PerfilSensorial perfilSensorial,
        List<NotaSensorialResposta> notas,
        List<String> fotos,
        FazendaResumo fazenda,
        TipoCafe tipo,
        boolean emEstoque,
        Integer estoque,
        StatusCafe status,
        String motivoReprovacao,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
