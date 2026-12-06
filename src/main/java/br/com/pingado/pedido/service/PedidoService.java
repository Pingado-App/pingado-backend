package br.com.pingado.pedido.service;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.cafe.service.EstoqueService;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.dto.AtualizarStatusPedidoRequisicao;
import br.com.pingado.pedido.dto.PedidoResposta;
import br.com.pingado.pedido.dto.PedidoResumo;
import br.com.pingado.pedido.entidade.ItemPedido;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;
import br.com.pingado.pedido.mapper.PedidoMapper;
import br.com.pingado.pedido.repository.PedidoRepository;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Consulta e ciclo de vida dos pedidos (RN27 e RN28).
 */
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoMapper mapper;
    private final GeradorPedidoService geradorPedidoService;
    private final EstoqueService estoqueService;
    private final PagamentoService pagamentoService;
    private final NotificacaoService notificacaoService;
    private final Clock relogio;

    // ------------------------------------------------------------------ cliente

    @Transactional(readOnly = true)
    public PaginaResposta<PedidoResumo> listarMeus(Usuario cliente, Pageable pageable) {
        return PaginaResposta.de(pedidoRepository.findByClienteIdOrderByCriadoEmDesc(cliente.getId(), pageable),
                mapper::paraResumo);
    }

    @Transactional(readOnly = true)
    public PedidoResposta buscarMeu(Usuario cliente, Long id) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(id, cliente.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Pedido", id));
        return paraResposta(pedido);
    }

    /** O cliente só cancela pedidos que ainda não foram pagos. */
    @Transactional
    public PedidoResposta cancelarMeu(Usuario cliente, Long id) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(id, cliente.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Pedido", id));
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Só é possível cancelar pedidos que ainda aguardam pagamento. "
                    + "Para pedidos pagos, fale com o time do Pingado.");
        }
        cancelar(pedido, "Cancelado pelo cliente.");
        pagamentoService.recusarSePendente(TipoReferenciaPagamento.PEDIDO, pedido.getId());
        return paraResposta(pedido);
    }

    // ------------------------------------------------------------------ admin

    @Transactional(readOnly = true)
    public PaginaResposta<PedidoResumo> listar(StatusPedido status, TipoPedido tipo, Pageable pageable) {
        return PaginaResposta.de(pedidoRepository.buscar(status, tipo, pageable), mapper::paraResumo);
    }

    @Transactional(readOnly = true)
    public PedidoResposta buscar(Long id) {
        return paraResposta(buscarEntidade(id));
    }

    /**
     * Avança o pedido na operação: EM_PREPARACAO → ENVIADO (com rastreio) → ENTREGUE, ou cancela.
     * Pagamento (AGUARDANDO_PAGAMENTO → PAGO) não passa por aqui: vem do pagamento aprovado.
     */
    @Transactional
    public PedidoResposta atualizarStatus(Long id, AtualizarStatusPedidoRequisicao req) {
        Pedido pedido = buscarEntidade(id);
        StatusPedido destino = req.status();

        if (destino == StatusPedido.PAGO) {
            throw new RegraNegocioException("O pedido passa para PAGO automaticamente quando o pagamento é aprovado.");
        }
        if (!pedido.getStatus().podeIrPara(destino)) {
            throw new RegraNegocioException("Não é possível mudar o pedido de " + pedido.getStatus() + " para " + destino + ".");
        }

        LocalDateTime agora = LocalDateTime.now(relogio);
        Usuario cliente = pedido.getCliente();
        switch (destino) {
            case EM_PREPARACAO -> pedido.setStatus(StatusPedido.EM_PREPARACAO);
            case ENVIADO -> {
                if (!StringUtils.hasText(req.codigoRastreio())) {
                    throw new RegraNegocioException("Informe o código de rastreio para marcar o pedido como enviado.");
                }
                pedido.setStatus(StatusPedido.ENVIADO);
                pedido.setCodigoRastreio(req.codigoRastreio().trim().toUpperCase());
                pedido.setEnviadoEm(agora);
                notificacaoService.pedidoEnviado(cliente.getEmail(), cliente.getNome(), pedido.getNumero(),
                        pedido.getCodigoRastreio());
            }
            case ENTREGUE -> {
                pedido.setStatus(StatusPedido.ENTREGUE);
                pedido.setEntregueEm(agora);
                notificacaoService.pedidoEntregue(cliente.getEmail(), cliente.getNome(), pedido.getNumero());
            }
            case CANCELADO -> {
                cancelar(pedido, StringUtils.hasText(req.motivo()) ? req.motivo().trim() : "Cancelado pelo Pingado.");
                pagamentoService.recusarSePendente(TipoReferenciaPagamento.PEDIDO, pedido.getId());
            }
            default -> throw new RegraNegocioException("Status não suportado: " + destino);
        }
        return paraResposta(pedido);
    }

    // ------------------------------------------------------------------ reações ao pagamento

    /**
     * Pagamento aprovado: baixa o estoque, marca como PAGO e ativa a assinatura que estava
     * aguardando o primeiro pagamento.
     */
    @Transactional
    public void confirmarPagamento(Long pedidoId) {
        Pedido pedido = buscarEntidade(pedidoId);
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Este pedido não está aguardando pagamento.");
        }
        geradorPedidoService.confirmarPagamento(pedido);

        Assinatura assinatura = pedido.getAssinatura();
        if (assinatura != null && assinatura.getStatus() == StatusAssinatura.AGUARDANDO_PAGAMENTO) {
            assinatura.setStatus(StatusAssinatura.ATIVA);
        }
        Usuario cliente = pedido.getCliente();
        notificacaoService.pedidoConfirmado(cliente.getEmail(), cliente.getNome(), pedido.getNumero(),
                pedido.getTotal(), pedido.getQuantidadePacotes());
    }

    /** Pagamento recusado: cancela o pedido (e a assinatura que dependia dele). */
    @Transactional
    public void recusarPagamento(Long pedidoId) {
        Pedido pedido = buscarEntidade(pedidoId);
        if (pedido.getStatus() == StatusPedido.AGUARDANDO_PAGAMENTO) {
            cancelar(pedido, "Pagamento recusado.");
        }
    }

    // ------------------------------------------------------------------ apoio

    /**
     * Cancela o pedido. Se ele já tinha baixado estoque (pago/em preparação), devolve os pacotes.
     * Se era o primeiro pedido de uma assinatura que nem chegou a ser paga, cancela a assinatura também.
     */
    private void cancelar(Pedido pedido, String motivo) {
        if (pedido.getStatus().estoqueBaixado()) {
            for (ItemPedido item : pedido.getItens()) {
                estoqueService.devolver(item.getCafe(), item.getQuantidade());
            }
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setMotivoCancelamento(motivo);
        pedido.setCanceladoEm(LocalDateTime.now(relogio));

        Assinatura assinatura = pedido.getAssinatura();
        if (assinatura != null && assinatura.getStatus() == StatusAssinatura.AGUARDANDO_PAGAMENTO) {
            assinatura.setStatus(StatusAssinatura.CANCELADA);
            assinatura.setCanceladaEm(LocalDateTime.now(relogio));
        }
    }

    private Pedido buscarEntidade(Long id) {
        return pedidoRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Pedido", id));
    }

    private PedidoResposta paraResposta(Pedido pedido) {
        return mapper.paraResposta(pedido,
                pagamentoService.resumoDe(TipoReferenciaPagamento.PEDIDO, pedido.getId()).orElse(null));
    }
}
