package br.com.pingado.assinatura.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Agendador da renovação mensal.
 *
 * <p>Cron "0 0 6 5 * *" = segundo 0, minuto 0, 6h, dia 5, todo mês, qualquer dia da semana
 * (horário de Brasília). Para testar sem esperar o dia 5, use
 * {@code POST /api/v1/admin/assinaturas/renovacao}.</p>
 */
@Component
@RequiredArgsConstructor
public class AgendamentoAssinatura {

    private final RenovacaoService renovacaoService;
    private final Clock relogio;

    @Scheduled(cron = "0 0 6 5 * *", zone = "America/Sao_Paulo")
    public void renovarMensalmente() {
        renovacaoService.processar(LocalDate.now(relogio));
    }
}
