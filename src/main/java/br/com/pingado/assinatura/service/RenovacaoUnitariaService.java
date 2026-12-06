package br.com.pingado.assinatura.service;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.repository.AssinaturaRepository;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.repository.CuradoriaRepository;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.service.GeradorPedidoService;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Processa a renovação de <b>uma</b> assinatura, em transação própria.
 *
 * <p>Por que separado do {@link RenovacaoService}? Com {@code REQUIRES_NEW}, cada assinatura é
 * gravada de forma independente: se uma falhar (ex.: sem estoque), as outras não são desfeitas.
 * E precisa ser outro bean para a anotação {@code @Transactional} funcionar (o Spring só aplica
 * transação em chamadas que passam pelo proxy, não em chamadas internas da mesma classe).</p>
 */
@Service
@RequiredArgsConstructor
public class RenovacaoUnitariaService {

    /** O que aconteceu com a assinatura nesta renovação. */
    public enum Desfecho {
        PEDIDO_GERADO,
        REATIVADA_E_PEDIDO_GERADO,
        PULADA,
        EM_PAUSA,
        ENCERRADA
    }

    private final AssinaturaRepository assinaturaRepository;
    private final CuradoriaRepository curadoriaRepository;
    private final GeradorPedidoService geradorPedidoService;
    private final PagamentoService pagamentoService;
    private final NotificacaoService notificacaoService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Desfecho processar(Long assinaturaId, Long curadoriaId) {
        Assinatura assinatura = assinaturaRepository.findById(assinaturaId)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Assinatura", assinaturaId));
        boolean reativada = false;

        // 1) Pausada: segue em pausa ou volta a ficar ativa (RN15).
        if (assinatura.getStatus() == StatusAssinatura.PAUSADA) {
            LocalDate retorno = assinatura.getPausadaAte();
            if (retorno != null && assinatura.getProximaRenovacao().isBefore(retorno)) {
                avancarUmMes(assinatura);
                return Desfecho.EM_PAUSA;
            }
            assinatura.setStatus(StatusAssinatura.ATIVA);
            assinatura.setPausadaAte(null);
            reativada = true;
        }

        // 2) Pediu para pular este mês (RN15).
        if (assinatura.isPularProximoMes()) {
            assinatura.setPularProximoMes(false);
            avancarUmMes(assinatura);
            return Desfecho.PULADA;
        }

        // 3) Presente sem meses restantes (RN26: não renova sozinho).
        if (assinatura.isDePresente() && assinatura.getMesesRestantes() != null && assinatura.getMesesRestantes() <= 0) {
            assinatura.setStatus(StatusAssinatura.ENCERRADA);
            return Desfecho.ENCERRADA;
        }

        // 4) Gera o pedido do mês. Compra: cobra no "cartão salvo" (simulado, aprovado). Presente: já foi pago.
        Curadoria curadoria = curadoriaRepository.findById(curadoriaId)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Curadoria", curadoriaId));
        Pedido pedido = geradorPedidoService.gerarDeAssinatura(assinatura, curadoria, true);
        Usuario cliente = assinatura.getCliente();
        if (!assinatura.isDePresente()) {
            pagamentoService.criarAprovado(cliente, TipoReferenciaPagamento.PEDIDO, pedido.getId(), pedido.getTotal());
        }
        notificacaoService.pedidoConfirmado(cliente.getEmail(), cliente.getNome(), pedido.getNumero(),
                pedido.getTotal(), pedido.getQuantidadePacotes());

        if (assinatura.isDePresente()) {
            int restantes = assinatura.getMesesRestantes() - 1;
            assinatura.setMesesRestantes(restantes);
            if (restantes == 1) {
                notificacaoService.presenteAcabando(cliente.getEmail(), cliente.getNome()); // RN26
            } else if (restantes == 0) {
                assinatura.setStatus(StatusAssinatura.ENCERRADA);
            }
        }
        avancarUmMes(assinatura);
        return reativada ? Desfecho.REATIVADA_E_PEDIDO_GERADO : Desfecho.PEDIDO_GERADO;
    }

    private void avancarUmMes(Assinatura assinatura) {
        assinatura.setProximaRenovacao(assinatura.getProximaRenovacao().plusMonths(1));
    }
}
