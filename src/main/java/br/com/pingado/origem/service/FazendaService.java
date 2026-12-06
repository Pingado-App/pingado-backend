package br.com.pingado.origem.service;

import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.SlugUtil;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.origem.dto.AlterarStatusParceriaRequisicao;
import br.com.pingado.origem.dto.FazendaRequisicao;
import br.com.pingado.origem.dto.FazendaResposta;
import br.com.pingado.origem.dto.FazendaResumo;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.StatusParceria;
import br.com.pingado.origem.mapper.OrigemMapper;
import br.com.pingado.origem.repository.FazendaRepository;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das fazendas, tanto da casa quanto parceiras.
 *
 * <p><b>RN01:</b> a fazenda de um parceiro nasce {@code PENDENTE}; só o admin aprova.
 * Fazendas da casa nascem {@code ATIVA}.</p>
 */
@Service
@RequiredArgsConstructor
public class FazendaService {

    private final FazendaRepository fazendaRepository;
    private final RegiaoService regiaoService;
    private final OrigemMapper mapper;
    private final NotificacaoService notificacaoService;

    // ------------------------------------------------------------------ público

    /** Fazendas visíveis no site: apenas as ativas. */
    @Transactional(readOnly = true)
    public List<FazendaResumo> listarPublicas() {
        return fazendaRepository.findByStatusParceriaOrderByNomeAsc(StatusParceria.ATIVA)
                .stream().map(mapper::paraResumo).toList();
    }

    /** Detalhe público; fazendas não ativas respondem 404. */
    @Transactional(readOnly = true)
    public FazendaResposta buscarPublicaPorSlug(String slug) {
        Fazenda fazenda = fazendaRepository.findBySlug(slug)
                .filter(Fazenda::isAtiva)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Fazenda", slug));
        return mapper.paraRespostaPublica(fazenda);
    }

    // ------------------------------------------------------------------ admin

    @Transactional(readOnly = true)
    public List<FazendaResposta> listarAdmin(StatusParceria status) {
        List<Fazenda> fazendas = status == null
                ? fazendaRepository.findAllByOrderByNomeAsc()
                : fazendaRepository.findByStatusParceriaOrderByNomeAsc(status);
        return fazendas.stream().map(mapper::paraRespostaCompleta).toList();
    }

    @Transactional(readOnly = true)
    public FazendaResposta buscarAdmin(Long id) {
        return mapper.paraRespostaCompleta(buscarEntidade(id));
    }

    /** Cria uma fazenda da casa (fornecedora da marca Pingado), já ativa. */
    @Transactional
    public FazendaResposta criarDaCasa(FazendaRequisicao req) {
        Fazenda fazenda = novaFazenda(req, StatusParceria.ATIVA, null);
        return mapper.paraRespostaCompleta(fazendaRepository.save(fazenda));
    }

    /** O admin edita os dados de qualquer fazenda. */
    @Transactional
    public FazendaResposta atualizarAdmin(Long id, FazendaRequisicao req) {
        Fazenda fazenda = buscarEntidade(id);
        aplicarEdicao(fazenda, req);
        return mapper.paraRespostaCompleta(fazenda);
    }

    /**
     * Aprova, suspende ou reativa uma parceria e, opcionalmente, ajusta a comissão.
     * Quando uma parceria pendente é aprovada, o parceiro recebe e-mail.
     */
    @Transactional
    public FazendaResposta alterarStatus(Long id, AlterarStatusParceriaRequisicao req) {
        Fazenda fazenda = buscarEntidade(id);
        if (fazenda.isDaCasa()) {
            throw new RegraNegocioException("Fazendas da casa não têm parceria para aprovar ou suspender.");
        }
        if (req.status() == StatusParceria.PENDENTE) {
            throw new RegraNegocioException("Uma parceria não pode voltar para PENDENTE.");
        }
        boolean aprovouAgora = fazenda.getStatusParceria() == StatusParceria.PENDENTE
                && req.status() == StatusParceria.ATIVA;

        fazenda.setStatusParceria(req.status());
        if (req.percentualComissao() != null) {
            fazenda.setPercentualComissao(req.percentualComissao());
        }
        if (aprovouAgora) {
            Usuario parceiro = fazenda.getParceiro();
            notificacaoService.parceriaAprovada(parceiro.getEmail(), parceiro.getNome(), fazenda.getNome());
        }
        return mapper.paraRespostaCompleta(fazenda);
    }

    // ------------------------------------------------------------------ parceiro

    /**
     * Cria a fazenda de um novo parceiro (chamado no cadastro de parceiro). Nasce PENDENTE (RN01).
     */
    @Transactional
    public Fazenda criarParaParceiro(Usuario parceiro, FazendaRequisicao req) {
        return fazendaRepository.save(novaFazenda(req, StatusParceria.PENDENTE, parceiro));
    }

    @Transactional(readOnly = true)
    public FazendaResposta minhaFazenda(Usuario parceiro) {
        return mapper.paraRespostaCompleta(buscarDoParceiro(parceiro));
    }

    @Transactional
    public FazendaResposta atualizarMinhaFazenda(Usuario parceiro, FazendaRequisicao req) {
        Fazenda fazenda = buscarDoParceiro(parceiro);
        aplicarEdicao(fazenda, req);
        return mapper.paraRespostaCompleta(fazenda);
    }

    /** Fazenda vinculada ao usuário parceiro logado. */
    @Transactional(readOnly = true)
    public Fazenda buscarDoParceiro(Usuario parceiro) {
        return fazendaRepository.findByParceiroId(parceiro.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhuma fazenda vinculada a esta conta."));
    }

    // ------------------------------------------------------------------ apoio

    @Transactional(readOnly = true)
    public Fazenda buscarEntidade(Long id) {
        return fazendaRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Fazenda", id));
    }

    private Fazenda novaFazenda(FazendaRequisicao req, StatusParceria status, Usuario parceiro) {
        Fazenda fazenda = new Fazenda();
        mapper.copiar(req, fazenda);
        fazenda.setRegiao(regiaoService.buscarEntidade(req.regiaoId()));
        fazenda.setSlug(SlugUtil.gerarUnico(req.nome(), fazendaRepository::existsBySlug));
        fazenda.setStatusParceria(status);
        fazenda.setParceiro(parceiro);
        return fazenda;
    }

    private void aplicarEdicao(Fazenda fazenda, FazendaRequisicao req) {
        mapper.copiar(req, fazenda);
        if (!fazenda.getRegiao().getId().equals(req.regiaoId())) {
            fazenda.setRegiao(regiaoService.buscarEntidade(req.regiaoId()));
        }
    }
}
