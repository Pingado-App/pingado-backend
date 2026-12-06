package br.com.pingado.cafe.service;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.NotaSensorial;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.repository.CafeRepository;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.compartilhado.util.SlugUtil;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.service.FazendaService;
import br.com.pingado.usuario.entidade.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Cafés do parceiro logado.
 *
 * <ul>
 *     <li><b>RN01</b>: só cadastra café com parceria ATIVA.</li>
 *     <li><b>RN02</b>: café nasce RASCUNHO e vai para PENDENTE_APROVACAO ao ser enviado para análise.</li>
 *     <li><b>RN03</b>: preço, estoque e fotos mudam livremente; mudar o que descreve o café
 *         (nome, variedade, processo, torra, notas, perfil, descrição...) devolve um café APROVADO para análise.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CafeParceiroService {

    private final CafeRepository cafeRepository;
    private final CafeMapper cafeMapper;
    private final FazendaService fazendaService;
    private final NotaSensorialService notaSensorialService;

    @Transactional(readOnly = true)
    public List<CafeResposta> listarMeus(Usuario parceiro) {
        Fazenda fazenda = fazendaService.buscarDoParceiro(parceiro);
        return cafeRepository.findByFazendaIdOrderByCriadoEmDesc(fazenda.getId())
                .stream().map(cafeMapper::paraRespostaGestao).toList();
    }

    @Transactional(readOnly = true)
    public CafeResposta buscarMeu(Usuario parceiro, Long id) {
        return cafeMapper.paraRespostaGestao(buscarDoParceiro(parceiro, id));
    }

    /** Cadastra um café como RASCUNHO (RN01 + RN02). */
    @Transactional
    public CafeResposta criar(Usuario parceiro, CafeRequisicao req) {
        Fazenda fazenda = fazendaService.buscarDoParceiro(parceiro);
        exigirParceriaAtiva(fazenda);

        Cafe cafe = new Cafe();
        cafeMapper.copiar(req, notaSensorialService.buscarTodas(req.notasSensoriaisIds()), cafe);
        cafe.setFazenda(fazenda);
        cafe.setTipo(TipoCafe.PARCEIRO);
        cafe.setStatus(StatusCafe.RASCUNHO);
        cafe.setSlug(SlugUtil.gerarUnico(fazenda.getNome() + " " + req.nome(), cafeRepository::existsBySlug));
        return cafeMapper.paraRespostaGestao(cafeRepository.save(cafe));
    }

    /** Edita o café aplicando a RN03. */
    @Transactional
    public CafeResposta atualizar(Usuario parceiro, Long id, CafeRequisicao req) {
        Cafe cafe = buscarDoParceiro(parceiro, id);
        DadosAnalisados antes = DadosAnalisados.de(cafe);

        List<NotaSensorial> notas = notaSensorialService.buscarTodas(req.notasSensoriaisIds());
        cafeMapper.copiar(req, notas, cafe);

        boolean mudouDescricaoDoCafe = !antes.equals(DadosAnalisados.de(cafe));
        if (mudouDescricaoDoCafe && cafe.getStatus() == StatusCafe.APROVADO) {
            cafe.setStatus(StatusCafe.PENDENTE_APROVACAO);
        }
        return cafeMapper.paraRespostaGestao(cafe);
    }

    /** Envia um rascunho (ou um café reprovado e já ajustado) para a análise do admin. */
    @Transactional
    public CafeResposta enviarParaAnalise(Usuario parceiro, Long id) {
        Cafe cafe = buscarDoParceiro(parceiro, id);
        exigirParceriaAtiva(cafe.getFazenda());
        if (cafe.getStatus() != StatusCafe.RASCUNHO && cafe.getStatus() != StatusCafe.REPROVADO) {
            throw new RegraNegocioException("Só rascunhos ou cafés reprovados podem ser enviados para análise.");
        }
        cafe.setStatus(StatusCafe.PENDENTE_APROVACAO);
        cafe.setMotivoReprovacao(null);
        return cafeMapper.paraRespostaGestao(cafe);
    }

    private Cafe buscarDoParceiro(Usuario parceiro, Long id) {
        Fazenda fazenda = fazendaService.buscarDoParceiro(parceiro);
        return cafeRepository.findWithFazendaById(id)
                .filter(c -> c.getFazenda().getId().equals(fazenda.getId()))
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Café", id));
    }

    private void exigirParceriaAtiva(Fazenda fazenda) {
        if (!fazenda.isAtiva()) {
            throw new RegraNegocioException(switch (fazenda.getStatusParceria()) {
                case PENDENTE -> "Sua parceria ainda está em análise. Assim que for aprovada, você poderá cadastrar cafés.";
                case SUSPENSA -> "Sua parceria está suspensa. Fale com o time do Pingado.";
                case ATIVA -> "Parceria ativa.";
            });
        }
    }

    /**
     * "Fotografia" dos dados que passam por análise (RN03). Se ela mudar numa edição,
     * o café aprovado volta para a fila de aprovação.
     */
    private record DadosAnalisados(String nome, String variedade, Processo processo, NivelTorra torra,
                                   BigDecimal pontuacaoSca, Integer altitude, String safra, String descricao,
                                   Integer docura, Integer acidez, Integer corpo, Set<Long> notas) {

        static DadosAnalisados de(Cafe c) {
            return new DadosAnalisados(c.getNome(), c.getVariedade(), c.getProcesso(), c.getNivelTorra(),
                    c.getPontuacaoSca(), c.getAltitude(), c.getSafra(), c.getDescricao(),
                    c.getDocura(), c.getAcidez(), c.getCorpo(),
                    c.getNotasSensoriais().stream().map(NotaSensorial::getId).collect(Collectors.toSet()));
        }
    }
}
