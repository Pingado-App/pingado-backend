package br.com.pingado.pagamento.service;

import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.pagamento.dto.PagamentoResposta;
import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.pagamento.dto.SimularPagamentoRequisicao;
import br.com.pingado.pagamento.entidade.MetodoPagamento;
import br.com.pingado.pagamento.entidade.Pagamento;
import br.com.pingado.pagamento.entidade.StatusPagamento;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.evento.PagamentoAprovadoEvento;
import br.com.pingado.pagamento.evento.PagamentoRecusadoEvento;
import br.com.pingado.pagamento.repository.PagamentoRepository;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Pagamentos simulados (RN29).
 *
 * <p>Fluxo da caixa e do presente: o pagamento nasce PENDENTE, e o front chama
 * {@code /pagamentos/{id}/simular} com APROVADO ou RECUSADO, imitando o retorno de um
 * gateway real (Pix ou cartão). Renovações de assinatura usam "cartão salvo" e nascem aprovadas.</p>
 */
@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ApplicationEventPublisher eventos;
    private final Clock relogio;

    /** Cria um pagamento pendente, aguardando a simulação. */
    @Transactional
    public Pagamento criarPendente(Usuario cliente, TipoReferenciaPagamento tipo, Long referenciaId,
                                   BigDecimal valor, MetodoPagamento metodo) {
        Pagamento pagamento = novo(cliente, tipo, referenciaId, valor, metodo);
        return pagamentoRepository.save(pagamento);
    }

    /**
     * Cria um pagamento já aprovado (cobrança no "cartão salvo" da renovação mensal).
     * Não publica evento: quem chama já trata o pedido como pago.
     */
    @Transactional
    public Pagamento criarAprovado(Usuario cliente, TipoReferenciaPagamento tipo, Long referenciaId, BigDecimal valor) {
        Pagamento pagamento = novo(cliente, tipo, referenciaId, valor, MetodoPagamento.CARTAO);
        pagamento.setStatus(StatusPagamento.APROVADO);
        pagamento.setPagoEm(LocalDateTime.now(relogio));
        return pagamentoRepository.save(pagamento);
    }

    @Transactional(readOnly = true)
    public PagamentoResposta buscarDoCliente(Usuario cliente, Long id) {
        return paraResposta(buscarEntidadeDoCliente(cliente, id));
    }

    /**
     * Simula a resposta do gateway e avisa os interessados por evento.
     *
     * @throws RegraNegocioException se o pagamento não estiver pendente
     */
    @Transactional
    public PagamentoResposta simular(Usuario cliente, Long id, SimularPagamentoRequisicao.Resultado resultado) {
        Pagamento pagamento = buscarEntidadeDoCliente(cliente, id);
        if (pagamento.getStatus() != StatusPagamento.PENDENTE) {
            throw new RegraNegocioException("Este pagamento já foi processado (" + pagamento.getStatus() + ").");
        }
        if (resultado == SimularPagamentoRequisicao.Resultado.APROVADO) {
            pagamento.setStatus(StatusPagamento.APROVADO);
            pagamento.setPagoEm(LocalDateTime.now(relogio));
            eventos.publishEvent(new PagamentoAprovadoEvento(pagamento.getId(), pagamento.getTipoReferencia(),
                    pagamento.getReferenciaId()));
        } else {
            pagamento.setStatus(StatusPagamento.RECUSADO);
            eventos.publishEvent(new PagamentoRecusadoEvento(pagamento.getId(), pagamento.getTipoReferencia(),
                    pagamento.getReferenciaId()));
        }
        return paraResposta(pagamento);
    }

    /** Marca como recusado um pagamento ainda pendente (ex.: cliente cancelou o pedido antes de pagar). */
    @Transactional
    public void recusarSePendente(TipoReferenciaPagamento tipo, Long referenciaId) {
        pagamentoRepository.findFirstByTipoReferenciaAndReferenciaIdOrderByIdDesc(tipo, referenciaId)
                .filter(p -> p.getStatus() == StatusPagamento.PENDENTE)
                .ifPresent(p -> p.setStatus(StatusPagamento.RECUSADO));
    }

    /** Resumo do último pagamento de um pedido/presente, para embutir nas respostas. */
    @Transactional(readOnly = true)
    public Optional<PagamentoResumo> resumoDe(TipoReferenciaPagamento tipo, Long referenciaId) {
        return pagamentoRepository.findFirstByTipoReferenciaAndReferenciaIdOrderByIdDesc(tipo, referenciaId)
                .map(p -> new PagamentoResumo(p.getId(), p.getValor(), p.getMetodo(), p.getStatus(), p.getPagoEm()));
    }

    private Pagamento buscarEntidadeDoCliente(Usuario cliente, Long id) {
        return pagamentoRepository.findByIdAndClienteId(id, cliente.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Pagamento", id));
    }

    private Pagamento novo(Usuario cliente, TipoReferenciaPagamento tipo, Long referenciaId,
                           BigDecimal valor, MetodoPagamento metodo) {
        Pagamento pagamento = new Pagamento();
        pagamento.setCliente(cliente);
        pagamento.setTipoReferencia(tipo);
        pagamento.setReferenciaId(referenciaId);
        pagamento.setValor(valor);
        pagamento.setMetodo(metodo);
        return pagamento;
    }

    private PagamentoResposta paraResposta(Pagamento p) {
        return new PagamentoResposta(p.getId(), p.getTipoReferencia(), p.getReferenciaId(), p.getValor(),
                p.getMetodo(), p.getStatus(), p.getCriadoEm(), p.getPagoEm());
    }
}
