package br.com.pingado.presente.service;

import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.evento.PagamentoAprovadoEvento;
import br.com.pingado.pagamento.evento.PagamentoRecusadoEvento;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Escuta os eventos de pagamento e atualiza os presentes.
 */
@Component
@RequiredArgsConstructor
public class PresentePagamentoListener {

    private final PresenteService presenteService;

    @EventListener
    public void aoAprovar(PagamentoAprovadoEvento evento) {
        if (evento.tipo() == TipoReferenciaPagamento.PRESENTE) {
            presenteService.confirmarPagamento(evento.referenciaId());
        }
    }

    @EventListener
    public void aoRecusar(PagamentoRecusadoEvento evento) {
        if (evento.tipo() == TipoReferenciaPagamento.PRESENTE) {
            presenteService.recusarPagamento(evento.referenciaId());
        }
    }
}
