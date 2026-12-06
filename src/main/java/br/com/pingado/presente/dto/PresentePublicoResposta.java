package br.com.pingado.presente.dto;

import br.com.pingado.presente.entidade.StatusPresente;

import java.time.LocalDate;

/**
 * O que a página pública de resgate mostra (sem valores nem e-mails).
 *
 * @param deQuem primeiro nome de quem deu o presente
 */
public record PresentePublicoResposta(
        String codigo,
        String nomePresenteado,
        String deQuem,
        String mensagem,
        String plano,
        Integer pacotesPorMes,
        Integer meses,
        StatusPresente status,
        LocalDate validadeResgate
) {
}
