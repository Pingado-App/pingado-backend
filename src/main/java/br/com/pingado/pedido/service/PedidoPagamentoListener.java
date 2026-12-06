package br.com.pingado.pedido.service;

import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.evento.PagamentoAprovadoEvento;
import br.com.pingado.pagamento.evento.PagamentoRecusadoEvento;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Escuta os eventos de pagamento e atualiza os pedidos.
 *
 * <p>{@link EventListener} roda na mesma transação de quem publicou: se o estoque tiver acabado,
 * a exceção desfaz também a aprovação do pagamento, e o cliente recebe a mensagem de erro.</p>
 */
@Component
@RequiredArgsConstructor
public class PedidoPagamentoListener {

    private final PedidoService pedidoService;

    @EventListener
    public void aoAprovar(PagamentoAprovadoEvento evento) {
        if (evento.tipo() == TipoReferenciaPagamento.PEDIDO) {
            pedidoService.confirmarPagamento(evento.referenciaId());
        }
    }

    @EventListener
    public void aoRecusar(PagamentoRecusadoEvento evento) {
        if (evento.tipo() == TipoReferenciaPagamento.PEDIDO) {
            pedidoService.recusarPagamento(evento.referenciaId());
        }
    }
}
