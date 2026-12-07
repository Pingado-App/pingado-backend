package br.com.pingado.curadoria.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.compartilhado.excecao.ConflitoException;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.curadoria.dto.CuradoriaRequisicao;
import br.com.pingado.curadoria.dto.CuradoriaResposta;
import br.com.pingado.curadoria.dto.CuradoriaResumo;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.entidade.CuradoriaCafe;
import br.com.pingado.curadoria.entidade.StatusCuradoria;
import br.com.pingado.curadoria.evento.CuradoriaPublicadaEvento;
import br.com.pingado.curadoria.mapper.CuradoriaMapper;
import br.com.pingado.curadoria.repository.CuradoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * Regras da Curadoria Mensal.
 *
 * <ul>
 *     <li><b>RN07</b>: uma curadoria por mês; para publicar, de 2 a 4 cafés aprovados.</li>
 *     <li>Depois de publicada, a curadoria não pode ser editada nem excluída
 *         (os assinantes já receberam/vão receber exatamente aquela seleção).</li>
 *     <li><b>RN08</b>: ao publicar, dispara {@link CuradoriaPublicadaEvento}; o domínio de assinatura
 *         escuta e avisa os assinantes por e-mail.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CuradoriaService {

    static final int MINIMO_CAFES = 2;
    static final int MAXIMO_CAFES = 4;

    private final CuradoriaRepository curadoriaRepository;
    private final CafeConsultaService cafeConsultaService;
    private final CuradoriaMapper mapper;
    private final Clock relogio;
    private final ApplicationEventPublisher eventos;

    // ------------------------------------------------------------------ público

    /**
     * Curadoria em vigor: a publicada do mês atual ou, se ainda não houver, a publicada mais recente.
     */
    @Transactional(readOnly = true)
    public CuradoriaResposta atual() {
        YearMonth mesAtual = YearMonth.now(relogio);
        return curadoriaRepository
                .findFirstByStatusAndMesReferenciaLessThanEqualOrderByMesReferenciaDesc(StatusCuradoria.PUBLICADA, mesAtual)
                .map(mapper::paraResposta)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ainda não há curadoria publicada."));
    }

    /** Histórico de curadorias publicadas (mais recente primeiro). */
    @Transactional(readOnly = true)
    public List<CuradoriaResumo> listarPublicadas() {
        return curadoriaRepository.findByStatusOrderByMesReferenciaDesc(StatusCuradoria.PUBLICADA)
                .stream().map(mapper::paraResumo).toList();
    }

    @Transactional(readOnly = true)
    public CuradoriaResposta buscarPublicadaPorMes(String mes) {
        YearMonth mesReferencia = converterMes(mes);
        return curadoriaRepository.findByMesReferenciaAndStatus(mesReferencia, StatusCuradoria.PUBLICADA)
                .map(mapper::paraResposta)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Curadoria do mês", mes));
    }

    /**
     * Curadoria publicada de um mês específico (usada na renovação do dia 5).
     */
    @Transactional(readOnly = true)
    public Optional<Curadoria> publicadaDoMes(YearMonth mes) {
        return curadoriaRepository.findByMesReferenciaAndStatus(mes, StatusCuradoria.PUBLICADA);
    }

    /**
     * Curadoria que um novo assinante recebe agora: a do mês atual ou a publicada mais recente.
     *
     * @throws RegraNegocioException se ainda não houver nenhuma curadoria publicada
     */
    @Transactional(readOnly = true)
    public Curadoria vigenteParaNovoPedido() {
        return curadoriaRepository
                .findFirstByStatusAndMesReferenciaLessThanEqualOrderByMesReferenciaDesc(
                        StatusCuradoria.PUBLICADA, YearMonth.now(relogio))
                .orElseThrow(() -> new RegraNegocioException(
                        "Ainda não há curadoria publicada. Volte em breve para assinar!"));
    }

    // ------------------------------------------------------------------ admin

    @Transactional(readOnly = true)
    public List<CuradoriaResumo> listarTodas() {
        return curadoriaRepository.findAllByOrderByMesReferenciaDesc().stream().map(mapper::paraResumo).toList();
    }

    @Transactional(readOnly = true)
    public CuradoriaResposta buscar(Long id) {
        return mapper.paraResposta(buscarEntidade(id));
    }

    @Transactional
    public CuradoriaResposta criar(CuradoriaRequisicao req) {
        YearMonth mes = converterMes(req.mesReferencia());
        if (curadoriaRepository.existsByMesReferencia(mes)) {
            throw new ConflitoException("Já existe uma curadoria para " + mes + ".");
        }
        Curadoria curadoria = new Curadoria();
        curadoria.setMesReferencia(mes);
        copiarTextos(req, curadoria);
        definirCafes(curadoria, req.cafesIds());
        return mapper.paraResposta(curadoriaRepository.save(curadoria));
    }

    @Transactional
    public CuradoriaResposta atualizar(Long id, CuradoriaRequisicao req) {
        Curadoria curadoria = buscarRascunho(id);
        YearMonth mes = converterMes(req.mesReferencia());
        if (curadoriaRepository.existsByMesReferenciaAndIdNot(mes, id)) {
            throw new ConflitoException("Já existe uma curadoria para " + mes + ".");
        }
        curadoria.setMesReferencia(mes);
        copiarTextos(req, curadoria);

        // Remove os itens antigos e grava a remoção antes de inserir os novos,
        // para não violar a restrição única (curadoria, café) se um café continuar na lista.
        curadoria.getCafes().clear();
        curadoriaRepository.flush();
        definirCafes(curadoria, req.cafesIds());
        return mapper.paraResposta(curadoria);
    }

    @Transactional
    public void excluir(Long id) {
        curadoriaRepository.delete(buscarRascunho(id));
    }

    /**
     * Publica a curadoria (RN07): de 2 a 4 cafés, todos visíveis no catálogo neste momento.
     */
    @Transactional
    public CuradoriaResposta publicar(Long id) {
        Curadoria curadoria = buscarRascunho(id);
        int quantidade = curadoria.getCafes().size();
        if (quantidade < MINIMO_CAFES || quantidade > MAXIMO_CAFES) {
            throw new RegraNegocioException("Para publicar, a curadoria precisa ter de "
                    + MINIMO_CAFES + " a " + MAXIMO_CAFES + " cafés (tem " + quantidade + ").");
        }
        curadoria.getCafes().forEach(item -> exigirVisivel(item.getCafe()));
        curadoria.setStatus(StatusCuradoria.PUBLICADA);
        curadoria.setPublicadaEm(LocalDateTime.now(relogio));
        eventos.publishEvent(new CuradoriaPublicadaEvento(curadoria.getId(),
                curadoria.getMesReferencia().toString(), curadoria.getTema(), curadoria.getTextoCurador()));
        return mapper.paraResposta(curadoria);
    }

    // ------------------------------------------------------------------ apoio

    private void definirCafes(Curadoria curadoria, List<Long> cafesIds) {
        if (new HashSet<>(cafesIds).size() != cafesIds.size()) {
            throw new RegraNegocioException("Um café não pode aparecer duas vezes na mesma curadoria.");
        }
        int ordem = 1;
        for (Long cafeId : cafesIds) {
            Cafe cafe = cafeConsultaService.buscarEntidade(cafeId);
            exigirVisivel(cafe);
            curadoria.getCafes().add(new CuradoriaCafe(curadoria, cafe, ordem++));
        }
    }

    private void exigirVisivel(Cafe cafe) {
        if (!cafe.isVisivelNoCatalogo()) {
            throw new RegraNegocioException("O café \"" + cafe.getNome()
                    + "\" não está disponível no catálogo (precisa estar aprovado e com a fazenda ativa).");
        }
    }

    private void copiarTextos(CuradoriaRequisicao req, Curadoria curadoria) {
        curadoria.setTema(req.tema().trim());
        curadoria.setTextoCurador(req.textoCurador().trim());
        curadoria.setAutorFala(req.autorFala() == null || req.autorFala().isBlank() ? null : req.autorFala().trim());
        curadoria.setImagemCapaUrl(req.imagemCapaUrl());
    }

    private Curadoria buscarEntidade(Long id) {
        return curadoriaRepository.findById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Curadoria", id));
    }

    private Curadoria buscarRascunho(Long id) {
        Curadoria curadoria = buscarEntidade(id);
        if (curadoria.isPublicada()) {
            throw new RegraNegocioException("Esta curadoria já foi publicada e não pode mais ser alterada.");
        }
        return curadoria;
    }

    private YearMonth converterMes(String mes) {
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Mês inválido: use o formato AAAA-MM, ex.: 2026-12.");
        }
    }
}
