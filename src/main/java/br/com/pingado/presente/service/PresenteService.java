package br.com.pingado.presente.service;

import br.com.pingado.assinatura.dto.AssinaturaResposta;
import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.mapper.AssinaturaMapper;
import br.com.pingado.assinatura.service.AssinaturaService;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.Dinheiro;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.pagamento.entidade.TipoReferenciaPagamento;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.plano.entidade.Plano;
import br.com.pingado.plano.service.PlanoService;
import br.com.pingado.presente.dto.PresentePublicoResposta;
import br.com.pingado.presente.dto.PresenteRequisicao;
import br.com.pingado.presente.dto.PresenteResposta;
import br.com.pingado.presente.dto.ResgatarPresenteRequisicao;
import br.com.pingado.presente.entidade.Presente;
import br.com.pingado.presente.entidade.StatusPresente;
import br.com.pingado.presente.repository.PresenteRepository;
import br.com.pingado.usuario.entidade.Endereco;
import br.com.pingado.usuario.entidade.Usuario;
import br.com.pingado.usuario.service.EnderecoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Assinatura de presente (RN23 a RN26).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PresenteService {

    /** Durações permitidas, em meses. */
    public static final Set<Integer> DURACOES = Set.of(3, 6, 12);
    /** RN23: 10% de desconto no presente de 12 meses. */
    public static final BigDecimal DESCONTO_12_MESES = new BigDecimal("10.00");
    /** RN24: o código vale por 6 meses depois do pagamento. */
    public static final int VALIDADE_MESES = 6;

    private static final String ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // sem 0/O, 1/I
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SecureRandom aleatorio = new SecureRandom();

    private final PresenteRepository presenteRepository;
    private final PlanoService planoService;
    private final PagamentoService pagamentoService;
    private final AssinaturaService assinaturaService;
    private final AssinaturaMapper assinaturaMapper;
    private final EnderecoService enderecoService;
    private final NotificacaoService notificacaoService;
    private final Clock relogio;

    // ------------------------------------------------------------------ compra

    /** Compra o presente; o e-mail para quem ganha só sai depois que o pagamento for aprovado. */
    @Transactional
    public PresenteResposta comprar(Usuario comprador, PresenteRequisicao req) {
        if (!DURACOES.contains(req.meses())) {
            throw new RegraNegocioException("O presente pode ser de 3, 6 ou 12 meses.");
        }
        String emailPresenteado = req.emailPresenteado().trim().toLowerCase(Locale.ROOT);
        if (emailPresenteado.equalsIgnoreCase(comprador.getEmail())) {
            throw new RegraNegocioException("O presente precisa ser para outra pessoa. Para você, assine a curadoria!");
        }
        Plano plano = planoService.buscarAtivo(req.planoId());

        Presente presente = new Presente();
        presente.setComprador(comprador);
        presente.setPlano(plano);
        presente.setMeses(req.meses());
        presente.setNomePresenteado(req.nomePresenteado().trim());
        presente.setEmailPresenteado(emailPresenteado);
        presente.setMensagem(req.mensagem() == null ? null : req.mensagem().trim());
        presente.setValor(calcularValor(plano, req.meses()));
        presente.setCodigo(gerarCodigoUnico());
        presente.setStatus(StatusPresente.AGUARDANDO_PAGAMENTO);
        presenteRepository.save(presente);

        pagamentoService.criarPendente(comprador, TipoReferenciaPagamento.PRESENTE, presente.getId(),
                presente.getValor(), req.metodoPagamento());
        return paraResposta(presente);
    }

    /** RN23: preço do plano × meses, com 10% de desconto no pacote de 12 meses. */
    public BigDecimal calcularValor(Plano plano, int meses) {
        BigDecimal cheio = Dinheiro.arredondar(plano.getPrecoMensal().multiply(BigDecimal.valueOf(meses)));
        return meses == 12 ? cheio.subtract(Dinheiro.percentual(cheio, DESCONTO_12_MESES)) : cheio;
    }

    @Transactional(readOnly = true)
    public List<PresenteResposta> listarEnviados(Usuario comprador) {
        return presenteRepository.findByCompradorIdOrderByCriadoEmDesc(comprador.getId())
                .stream().map(this::paraResposta).toList();
    }

    // ------------------------------------------------------------------ resgate

    /** Página pública do presente (o link do e-mail). Não mostra valores nem e-mails. */
    @Transactional(readOnly = true)
    public PresentePublicoResposta buscarPublico(String codigo) {
        Presente p = buscarPorCodigo(codigo);
        if (p.getStatus() == StatusPresente.AGUARDANDO_PAGAMENTO || p.getStatus() == StatusPresente.CANCELADO) {
            throw RecursoNaoEncontradoException.de("Presente", codigo);
        }
        return new PresentePublicoResposta(p.getCodigo(), p.getNomePresenteado(),
                p.getComprador().getNome().trim().split("\\s+")[0], p.getMensagem(), p.getPlano().getNome(),
                p.getPlano().getQuantidadePacotes(), p.getMeses(), p.getStatus(), p.getValidadeResgate());
    }

    /**
     * Resgata o presente (RN25): cria a assinatura de presente na conta de quem está logado,
     * já com o primeiro pedido, e avisa quem deu o presente.
     */
    @Transactional
    public AssinaturaResposta resgatar(Usuario usuario, String codigo, ResgatarPresenteRequisicao req) {
        Presente presente = buscarPorCodigo(codigo);
        switch (presente.getStatus()) {
            case ENVIADO -> { /* ok */ }
            case RESGATADO -> throw new RegraNegocioException("Este presente já foi resgatado.");
            case EXPIRADO -> throw new RegraNegocioException("Este presente expirou.");
            default -> throw RecursoNaoEncontradoException.de("Presente", codigo);
        }
        if (presente.getValidadeResgate() != null && LocalDate.now(relogio).isAfter(presente.getValidadeResgate())) {
            throw new RegraNegocioException("Este presente expirou em " + DATA_BR.format(presente.getValidadeResgate()) + ".");
        }
        if (presente.getComprador().getId().equals(usuario.getId())) {
            throw new RegraNegocioException("Você não pode resgatar um presente que você mesmo deu.");
        }
        Endereco endereco = enderecoService.buscarDoUsuario(usuario, req.enderecoId());

        Assinatura assinatura = assinaturaService.criarDePresente(usuario, presente.getPlano(), req.moagem(), endereco,
                presente.getMeses(), presente.getValor());

        presente.setStatus(StatusPresente.RESGATADO);
        presente.setResgatadoPor(usuario);
        presente.setResgatadoEm(LocalDateTime.now(relogio));
        Usuario comprador = presente.getComprador();
        notificacaoService.presenteResgatado(comprador.getEmail(), comprador.getNome(), usuario.getNome());
        return assinaturaMapper.paraResposta(assinatura);
    }

    // ------------------------------------------------------------------ reações ao pagamento

    /** Pagamento aprovado: define a validade e envia o e-mail com o código para quem ganhou (RN24). */
    @Transactional
    public void confirmarPagamento(Long presenteId) {
        Presente presente = buscarEntidade(presenteId);
        if (presente.getStatus() != StatusPresente.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Este presente não está aguardando pagamento.");
        }
        presente.setStatus(StatusPresente.ENVIADO);
        presente.setValidadeResgate(LocalDate.now(relogio).plusMonths(VALIDADE_MESES));
        notificacaoService.presenteRecebido(presente.getEmailPresenteado(), presente.getNomePresenteado(),
                presente.getComprador().getNome(), presente.getMensagem(), presente.getPlano().getNome(),
                presente.getMeses(), presente.getCodigo(), DATA_BR.format(presente.getValidadeResgate()));
    }

    @Transactional
    public void recusarPagamento(Long presenteId) {
        Presente presente = buscarEntidade(presenteId);
        if (presente.getStatus() == StatusPresente.AGUARDANDO_PAGAMENTO) {
            presente.setStatus(StatusPresente.CANCELADO);
        }
    }

    /** Rotina diária: presentes não resgatados dentro da validade viram EXPIRADOS. */
    @Transactional
    public int expirarVencidos() {
        int expirados = presenteRepository.expirarVencidos(LocalDate.now(relogio),
                StatusPresente.ENVIADO, StatusPresente.EXPIRADO);
        if (expirados > 0) {
            log.info("{} presente(s) expirado(s).", expirados);
        }
        return expirados;
    }

    // ------------------------------------------------------------------ apoio

    /** Gera um código no formato PING-XXXX-XXXX que ainda não exista. */
    String gerarCodigoUnico() {
        String codigo;
        do {
            codigo = "PING-" + blocoAleatorio() + "-" + blocoAleatorio();
        } while (presenteRepository.existsByCodigo(codigo));
        return codigo;
    }

    private String blocoAleatorio() {
        StringBuilder bloco = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            bloco.append(ALFABETO_CODIGO.charAt(aleatorio.nextInt(ALFABETO_CODIGO.length())));
        }
        return bloco.toString();
    }

    private Presente buscarPorCodigo(String codigo) {
        return presenteRepository.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Presente", codigo));
    }

    private Presente buscarEntidade(Long id) {
        return presenteRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Presente", id));
    }

    private PresenteResposta paraResposta(Presente p) {
        BigDecimal cheio = Dinheiro.arredondar(p.getPlano().getPrecoMensal().multiply(BigDecimal.valueOf(p.getMeses())));
        return new PresenteResposta(p.getId(), p.getCodigo(), planoService.paraResposta(p.getPlano()), p.getMeses(),
                cheio, p.getValor(), p.getNomePresenteado(), p.getEmailPresenteado(), p.getMensagem(), p.getStatus(),
                p.getValidadeResgate(), p.getResgatadoEm(), p.getCriadoEm(),
                pagamentoService.resumoDe(TipoReferenciaPagamento.PRESENTE, p.getId()).orElse(null));
    }
}
