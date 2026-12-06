package br.com.pingado.origem.dto;

import br.com.pingado.origem.entidade.StatusParceria;

import java.math.BigDecimal;

/**
 * Detalhe da fazenda.
 *
 * <p>Os campos {@code statusParceria}, {@code percentualComissao}, {@code parceiroNome} e
 * {@code parceiroEmail} só são preenchidos nas visões do admin e do próprio parceiro; na visão
 * pública ficam nulos e não aparecem no JSON.</p>
 */
public record FazendaResposta(
        Long id,
        String nome,
        String slug,
        RegiaoResposta regiao,
        String cidade,
        String produtor,
        String historia,
        Integer anoFundacao,
        String fotoUrl,
        boolean daCasa,
        StatusParceria statusParceria,
        BigDecimal percentualComissao,
        String parceiroNome,
        String parceiroEmail
) {
}
