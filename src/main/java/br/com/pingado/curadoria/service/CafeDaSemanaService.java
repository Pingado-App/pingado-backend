package br.com.pingado.curadoria.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.curadoria.dto.CafeDaSemanaRequisicao;
import br.com.pingado.curadoria.dto.CafeDaSemanaResposta;
import br.com.pingado.curadoria.entidade.CafeDaSemana;
import br.com.pingado.curadoria.mapper.CuradoriaMapper;
import br.com.pingado.curadoria.repository.CafeDaSemanaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Café da semana: destaque editorial da home (não se compra, RN06).
 */
@Service
@RequiredArgsConstructor
public class CafeDaSemanaService {

    private final CafeDaSemanaRepository repository;
    private final CafeConsultaService cafeConsultaService;
    private final CuradoriaMapper mapper;
    private final Clock relogio;

    /** Destaque em vigor hoje. */
    @Transactional(readOnly = true)
    public CafeDaSemanaResposta atual() {
        return repository.findFirstBySemanaInicioLessThanEqualOrderBySemanaInicioDesc(LocalDate.now(relogio))
                .map(mapper::paraResposta)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ainda não há café da semana definido."));
    }

    /** Últimos 12 destaques (inclui semanas futuras já programadas). */
    @Transactional(readOnly = true)
    public List<CafeDaSemanaResposta> historico() {
        return repository.findTop12ByOrderBySemanaInicioDesc().stream().map(mapper::paraResposta).toList();
    }

    /**
     * Define (ou substitui) o café de uma semana. A data é ajustada para a segunda-feira.
     */
    @Transactional
    public CafeDaSemanaResposta definir(CafeDaSemanaRequisicao req) {
        Cafe cafe = cafeConsultaService.buscarEntidade(req.cafeId());
        if (!cafe.isVisivelNoCatalogo()) {
            throw new RegraNegocioException("O café escolhido precisa estar aprovado e com a fazenda ativa.");
        }
        LocalDate base = req.semanaInicio() != null ? req.semanaInicio() : LocalDate.now(relogio);
        LocalDate segunda = base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        CafeDaSemana destaque = repository.findBySemanaInicio(segunda).orElseGet(CafeDaSemana::new);
        destaque.setSemanaInicio(segunda);
        destaque.setCafe(cafe);
        destaque.setTextoDestaque(req.textoDestaque());
        return mapper.paraResposta(repository.save(destaque));
    }
}
