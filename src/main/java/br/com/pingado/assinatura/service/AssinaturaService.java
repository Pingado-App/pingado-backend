package br.com.pingado.assinatura.service;

import br.com.pingado.assinatura.dto.AlterarAssinaturaRequisicao;
import br.com.pingado.assinatura.dto.AssinarRequisicao;
import br.com.pingado.assinatura.dto.AssinaturaCriadaResposta;
import br.com.pingado.assinatura.dto.AssinaturaResposta;
import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.OrigemAssinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.mapper.AssinaturaMapper;
import br.com.pingado.assinatura.repository.AssinaturaRepository;
import br.com.pingado.cafe.entidade.Moagem;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.service.CuradoriaService;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.pagamento.entidade.Pagamento;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.entidade.Pedido;
import br.com.pingado.pedido.mapper.PedidoMapper;
import br.com.pingado.pedido.service.GeradorPedidoService;
import br.com.pingado.plano.entidade.Plano;
import br.com.pingado.plano.service.PlanoService;
import br.com.pingado.usuario.entidade.Endereco;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.EnderecoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

/**
 * Regras da Assinatura da Curadoria.
 *
 * <ul>
 *     <li>Na adesão, o cliente já recebe a curadoria vigente: o 1º pedido nasce aguardando pagamento;
 *         aprovado, a assinatura fica ATIVA. A próxima renovação é o dia 5 do mês seguinte.</li>
 *     <li>Um cliente tem no máximo uma assinatura própria em vigor (assinaturas de presente são à parte).</li>
 *     <li><b>RN15</b>: pular o mês só até a véspera da renovação (dia 4); pausa de 1 a 3 meses.</li>
 *     <li><b>RN16</b>: cancelar vale a partir do próximo ciclo; pedidos já gerados continuam.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AssinaturaService {

    private static final EnumSet<StatusAssinatura> EM_VIGOR_OU_PENDENTE = EnumSet.of(
            StatusAssinatura.AGUARDANDO_PAGAMENTO, StatusAssinatura.ATIVA, StatusAssinatura.PAUSADA);

    private final AssinaturaRepository assinaturaRepository;
    private final PlanoService planoService;
    private final EnderecoService enderecoService;
    private final CuradoriaService curadoriaService;
    private final GeradorPedidoService geradorPedidoService;
    private final PagamentoService pagamentoService;
    private final NotificacaoService notificacaoService;
    private final AssinaturaMapper mapper;
    private final PedidoMapper pedidoMapper;
    private final Clock relogio;

    // ------------------------------------------------------------------ adesão

    /**
     * Assina a curadoria: cria a assinatura, o primeiro pedido (curadoria vigente) e o pagamento pendente.
     */
    @Transactional
    public AssinaturaCriadaResposta assinar(Usuario cliente, AssinarRequisicao req) {
        if (assinaturaRepository.existsByClienteIdAndOrigemAndStatusIn(cliente.getId(), OrigemAssinatura.COMPRA,
                EM_VIGOR_OU_PENDENTE)) {
            throw new ConflitoException("Você já tem uma assinatura. Para mudar de plano, altere a assinatura atual.");
        }
        Plano plano = planoService.buscarAtivo(req.planoId());
        Endereco endereco = enderecoService.buscarDoUsuario(cliente, req.enderecoId());
        Curadoria curadoria = curadoriaService.vigenteParaNovoPedido();

        Assinatura assinatura = nova(cliente, plano, req.moagem(), endereco, OrigemAssinatura.COMPRA, plano.getPrecoMensal());
        assinatura.setStatus(StatusAssinatura.AGUARDANDO_PAGAMENTO);
        assinaturaRepository.save(assinatura);

        Pedido pedido = geradorPedidoService.gerarDeAssinatura(assinatura, curadoria, false);
        Pagamento pagamento = pagamentoService.criarPendente(cliente, TipoReferenciaPagamento.PEDIDO, pedido.getId(),
                pedido.getTotal(), req.metodoPagamento());

        return new AssinaturaCriadaResposta(mapper.paraResposta(assinatura),
                pedidoMapper.paraResposta(pedido, resumo(pagamento)));
    }

    /**
     * Cria a assinatura de quem resgatou um presente (RN25). Já sai ATIVA e com o primeiro pedido pago,
     * porque o comprador pagou tudo antecipado.
     *
     * @param valorTotal valor pago pelo comprador (usado para calcular o valor de cada mês)
     */
    @Transactional
    public Assinatura criarDePresente(Usuario presenteado, Plano plano, Moagem moagem, Endereco endereco,
                                      int meses, BigDecimal valorTotal) {
        Curadoria curadoria = curadoriaService.vigenteParaNovoPedido();
        BigDecimal valorMensal = valorTotal.divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP);

        Assinatura assinatura = nova(presenteado, plano, moagem, endereco, OrigemAssinatura.PRESENTE, valorMensal);
        assinatura.setStatus(StatusAssinatura.ATIVA);
        assinatura.setMesesRestantes(meses);
        assinaturaRepository.save(assinatura);

        Pedido pedido = geradorPedidoService.gerarDeAssinatura(assinatura, curadoria, true);
        assinatura.setMesesRestantes(meses - 1);
        if (assinatura.getMesesRestantes() == 0) {
            assinatura.setStatus(StatusAssinatura.ENCERRADA);
        }
        notificacaoService.pedidoConfirmado(presenteado.getEmail(), presenteado.getNome(), pedido.getNumero(),
                pedido.getTotal(), pedido.getQuantidadePacotes());
        return assinatura;
    }

    // ------------------------------------------------------------------ consulta

    @Transactional(readOnly = true)
    public List<AssinaturaResposta> listarMinhas(Usuario cliente) {
        return assinaturaRepository.findByClienteIdOrderByCriadaEmDesc(cliente.getId())
                .stream().map(mapper::paraResposta).toList();
    }

    @Transactional(readOnly = true)
    public AssinaturaResposta buscarMinha(Usuario cliente, Long id) {
        return mapper.paraResposta(buscarDoCliente(cliente, id));
    }

    @Transactional(readOnly = true)
    public PaginaResposta<AssinaturaResposta> listarAdmin(StatusAssinatura status, Pageable pageable) {
        var pagina = status == null
                ? assinaturaRepository.findAllByOrderByCriadaEmDesc(pageable)
                : assinaturaRepository.findByStatusOrderByCriadaEmDesc(status, pageable);
        return PaginaResposta.de(pagina, mapper::paraResposta);
    }

    // ------------------------------------------------------------------ gestão pelo cliente

    /** Muda plano, moagem e/ou endereço. Vale a partir da próxima renovação. */
    @Transactional
    public AssinaturaResposta alterar(Usuario cliente, Long id, AlterarAssinaturaRequisicao req) {
        Assinatura assinatura = buscarEmVigor(cliente, id);
        if (req.planoId() != null && !req.planoId().equals(assinatura.getPlano().getId())) {
            if (assinatura.isDePresente()) {
                throw new RegraNegocioException("O plano de uma assinatura de presente não pode ser alterado.");
            }
            Plano novo = planoService.buscarAtivo(req.planoId());
            assinatura.setPlano(novo);
            assinatura.setValorMensal(novo.getPrecoMensal());
        }
        if (req.moagem() != null) {
            assinatura.setMoagem(req.moagem());
        }
        if (req.enderecoId() != null) {
            assinatura.setEndereco(enderecoService.buscarDoUsuario(cliente, req.enderecoId()));
        }
        return mapper.paraResposta(assinatura);
    }

    /** RN15: pula a próxima entrega, desde que seja pedido até a véspera do dia 5. */
    @Transactional
    public AssinaturaResposta pularProximoMes(Usuario cliente, Long id) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (assinatura.getStatus() != StatusAssinatura.ATIVA) {
            throw new RegraNegocioException("Só assinaturas ativas podem pular um mês.");
        }
        if (!LocalDate.now(relogio).isBefore(assinatura.getProximaRenovacao())) {
            throw new RegraNegocioException("O prazo para pular este mês terminou no dia "
                    + (Assinatura.DIA_RENOVACAO - 1) + ".");
        }
        assinatura.setPularProximoMes(true);
        return mapper.paraResposta(assinatura);
    }

    /** Desfaz o "pular mês" (também só até a véspera da renovação). */
    @Transactional
    public AssinaturaResposta desfazerPulo(Usuario cliente, Long id) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (!assinatura.isPularProximoMes()) {
            throw new RegraNegocioException("Esta assinatura não está marcada para pular o mês.");
        }
        if (!LocalDate.now(relogio).isBefore(assinatura.getProximaRenovacao())) {
            throw new RegraNegocioException("A renovação deste mês já foi processada.");
        }
        assinatura.setPularProximoMes(false);
        return mapper.paraResposta(assinatura);
    }

    /** RN15: pausa por 1 a 3 meses; a assinatura volta sozinha na renovação seguinte à pausa. */
    @Transactional
    public AssinaturaResposta pausar(Usuario cliente, Long id, int meses) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (assinatura.getStatus() != StatusAssinatura.ATIVA) {
            throw new RegraNegocioException("Só assinaturas ativas podem ser pausadas.");
        }
        if (assinatura.isDePresente()) {
            throw new RegraNegocioException("Assinaturas de presente não podem ser pausadas.");
        }
        assinatura.setStatus(StatusAssinatura.PAUSADA);
        assinatura.setPausadaAte(assinatura.getProximaRenovacao().plusMonths(meses));
        assinatura.setPularProximoMes(false);
        return mapper.paraResposta(assinatura);
    }

    /** Reativa antes do fim da pausa. A próxima entrega volta a ser a da próxima renovação. */
    @Transactional
    public AssinaturaResposta reativar(Usuario cliente, Long id) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (assinatura.getStatus() != StatusAssinatura.PAUSADA) {
            throw new RegraNegocioException("Só assinaturas pausadas podem ser reativadas.");
        }
        assinatura.setStatus(StatusAssinatura.ATIVA);
        assinatura.setPausadaAte(null);
        return mapper.paraResposta(assinatura);
    }

    /** RN16: cancela a partir do próximo ciclo; pedidos já gerados seguem normalmente. */
    @Transactional
    public AssinaturaResposta cancelar(Usuario cliente, Long id) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (assinatura.getStatus() == StatusAssinatura.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Esta assinatura ainda aguarda o primeiro pagamento: "
                    + "cancele o pedido pendente em \"Meus pedidos\".");
        }
        if (!assinatura.isEmVigor()) {
            throw new RegraNegocioException("Esta assinatura já está " + assinatura.getStatus() + ".");
        }
        assinatura.setStatus(StatusAssinatura.CANCELADA);
        assinatura.setCanceladaEm(LocalDateTime.now(relogio));
        assinatura.setPularProximoMes(false);
        return mapper.paraResposta(assinatura);
    }

    // ------------------------------------------------------------------ apoio

    private Assinatura nova(Usuario cliente, Plano plano, Moagem moagem, Endereco endereco,
                            OrigemAssinatura origem, BigDecimal valorMensal) {
        Assinatura assinatura = new Assinatura();
        assinatura.setCliente(cliente);
        assinatura.setPlano(plano);
        assinatura.setMoagem(moagem);
        assinatura.setEndereco(endereco);
        assinatura.setOrigem(origem);
        assinatura.setValorMensal(valorMensal);
        assinatura.setProximaRenovacao(Assinatura.proximoDiaDeRenovacaoApos(LocalDate.now(relogio)));
        return assinatura;
    }

    private Assinatura buscarDoCliente(Usuario cliente, Long id) {
        return assinaturaRepository.findByIdAndClienteId(id, cliente.getId())
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Assinatura", id));
    }

    private Assinatura buscarEmVigor(Usuario cliente, Long id) {
        Assinatura assinatura = buscarDoCliente(cliente, id);
        if (!assinatura.isEmVigor()) {
            throw new RegraNegocioException("Só é possível alterar assinaturas ativas ou pausadas.");
        }
        return assinatura;
    }

    private PagamentoResumo resumo(Pagamento p) {
        return new PagamentoResumo(p.getId(), p.getValor(), p.getMetodo(), p.getStatus(), p.getPagoEm());
    }
}
