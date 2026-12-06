package br.com.pingado.presente.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Rotina diária (3h30) que expira presentes não resgatados dentro da validade (RN24).
 */
@Component
@RequiredArgsConstructor
public class AgendamentoPresente {

    private final PresenteService presenteService;

    @Scheduled(cron = "0 30 3 * * *", zone = "America/Sao_Paulo")
    public void expirarPresentesVencidos() {
        presenteService.expirarVencidos();
    }
}
