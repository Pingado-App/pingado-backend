package br.com.pingado.cafe.service;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.dto.FiltroCafe;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.repository.CafeRepository;
import br.com.pingado.cafe.repository.CafeSpecifications;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.SlugUtil;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.service.FazendaService;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestão de cafés pelo admin: cafés da casa e curadoria de qualidade dos cafés de parceiros.
 */
@Service
@RequiredArgsConstructor
public class CafeAdminService {

    private final CafeRepository cafeRepository;
    private final CafeMapper cafeMapper;
    private final FazendaService fazendaService;
    private final NotaSensorialService notaSensorialService;
    private final NotificacaoService notificacaoService;

    /** Lista todos os cafés (qualquer status), com os mesmos filtros do catálogo + status. */
    @Transactional(readOnly = true)
    public PaginaResposta<CafeResposta> listar(FiltroCafe filtro, Pageable pageable) {
        return PaginaResposta.de(cafeRepository.findAll(CafeSpecifications.comFiltros(filtro), pageable),
                cafeMapper::paraRespostaGestao);
    }

    @Transactional(readOnly = true)
    public CafeResposta buscar(Long id) {
        return cafeMapper.paraRespostaGestao(buscarEntidade(id));
    }

    /** Fila de aprovação: cafés de parceiros aguardando análise, do mais antigo ao mais novo. */
    @Transactional(readOnly = true)
    public List<CafeResposta> pendentes() {
        return cafeRepository.findByStatusOrderByAtualizadoEmAsc(StatusCafe.PENDENTE_APROVACAO)
                .stream().map(cafeMapper::paraRespostaGestao).toList();
    }

    /**
     * Cadastra um café da casa. Precisa ser de uma fazenda da casa e já nasce APROVADO.
     */
    @Transactional
    public CafeResposta criarDaCasa(CafeRequisicao req) {
        if (req.fazendaId() == null) {
            throw new RegraNegocioException("Informe a fazenda (fazendaId) do café da casa.");
        }
        Fazenda fazenda = fazendaService.buscarEntidade(req.fazendaId());
        if (!fazenda.isDaCasa()) {
            throw new RegraNegocioException(
                    "Esta fazenda é parceira: os cafés dela são cadastrados pelo próprio parceiro.");
        }
        Cafe cafe = new Cafe();
        cafeMapper.copiar(req, notaSensorialService.buscarTodas(req.notasSensoriaisIds()), cafe);
        cafe.setFazenda(fazenda);
        cafe.setTipo(TipoCafe.CASA);
        cafe.setStatus(StatusCafe.APROVADO);
        cafe.setSlug(SlugUtil.gerarUnico(req.nome(), cafeRepository::existsBySlug));
        return cafeMapper.paraRespostaGestao(cafeRepository.save(cafe));
    }

    /** Edita um café da casa. Cafés de parceiros só o próprio parceiro edita. */
    @Transactional
    public CafeResposta atualizarDaCasa(Long id, CafeRequisicao req) {
        Cafe cafe = buscarEntidade(id);
        if (cafe.getTipo() != TipoCafe.CASA) {
            throw new RegraNegocioException("Cafés de parceiros são editados pelo próprio parceiro.");
        }
        if (req.fazendaId() != null && !req.fazendaId().equals(cafe.getFazenda().getId())) {
            Fazenda nova = fazendaService.buscarEntidade(req.fazendaId());
            if (!nova.isDaCasa()) {
                throw new RegraNegocioException("Um café da casa só pode pertencer a uma fazenda da casa.");
            }
            cafe.setFazenda(nova);
        }
        cafeMapper.copiar(req, notaSensorialService.buscarTodas(req.notasSensoriaisIds()), cafe);
        return cafeMapper.paraRespostaGestao(cafe);
    }

    /** Tira um café do catálogo (exclusão lógica: o histórico de pedidos continua íntegro). */
    @Transactional
    public CafeResposta inativar(Long id) {
        Cafe cafe = buscarEntidade(id);
        cafe.setStatus(StatusCafe.INATIVO);
        return cafeMapper.paraRespostaGestao(cafe);
    }

    /** Devolve ao catálogo um café inativado. */
    @Transactional
    public CafeResposta reativar(Long id) {
        Cafe cafe = buscarEntidade(id);
        if (cafe.getStatus() != StatusCafe.INATIVO) {
            throw new RegraNegocioException("Só cafés inativos podem ser reativados.");
        }
        cafe.setStatus(StatusCafe.APROVADO);
        return cafeMapper.paraRespostaGestao(cafe);
    }

    /** Aprova um café de parceiro (RN02) e avisa o parceiro por e-mail. */
    @Transactional
    public CafeResposta aprovar(Long id) {
        Cafe cafe = buscarPendente(id);
        cafe.setStatus(StatusCafe.APROVADO);
        cafe.setMotivoReprovacao(null);
        Usuario parceiro = cafe.getFazenda().getParceiro();
        notificacaoService.cafeAprovado(parceiro.getEmail(), parceiro.getNome(), cafe.getNome(), cafe.getSlug());
        return cafeMapper.paraRespostaGestao(cafe);
    }

    /** Reprova com motivo obrigatório (RN04) e avisa o parceiro por e-mail. */
    @Transactional
    public CafeResposta reprovar(Long id, String motivo) {
        Cafe cafe = buscarPendente(id);
        cafe.setStatus(StatusCafe.REPROVADO);
        cafe.setMotivoReprovacao(motivo.trim());
        Usuario parceiro = cafe.getFazenda().getParceiro();
        notificacaoService.cafeReprovado(parceiro.getEmail(), parceiro.getNome(), cafe.getNome(), motivo.trim());
        return cafeMapper.paraRespostaGestao(cafe);
    }

    private Cafe buscarPendente(Long id) {
        Cafe cafe = buscarEntidade(id);
        if (cafe.getStatus() != StatusCafe.PENDENTE_APROVACAO) {
            throw new RegraNegocioException("Este café não está aguardando aprovação.");
        }
        return cafe;
    }

    private Cafe buscarEntidade(Long id) {
        return cafeRepository.findWithFazendaById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Café", id));
    }
}
