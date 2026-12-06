package br.com.pingado.cafe.service;

import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.dto.CafeResumo;
import br.com.pingado.cafe.dto.FiltroCafe;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.repository.CafeRepository;
import br.com.pingado.cafe.repository.CafeSpecifications;
import br.com.pingado.compartilhado.dto.PaginaResposta;
import br.com.pingado.compartilhado.excecao.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consultas públicas do catálogo. Só enxerga cafés visíveis (RN02: aprovado + fazenda ativa).
 */
@Service
@RequiredArgsConstructor
public class CafeConsultaService {

    private final CafeRepository cafeRepository;
    private final CafeMapper cafeMapper;

    /**
     * Catálogo paginado com filtros.
     *
     * <p>Obs.: a ordenação "destaques pagos primeiro, depois melhores avaliados" (RN06)
     * entra nas próximas fases, junto com destaques e avaliações.</p>
     */
    @Transactional(readOnly = true)
    public PaginaResposta<CafeResumo> listarCatalogo(FiltroCafe filtro, Pageable pageable) {
        FiltroCafe semStatus = new FiltroCafe(filtro.busca(), filtro.processo(), filtro.torra(), filtro.notas(),
                filtro.regiaoId(), filtro.fazendaId(), filtro.tipo(), filtro.precoMin(), filtro.precoMax(), null);
        var spec = CafeSpecifications.visivelNoCatalogo().and(CafeSpecifications.comFiltros(semStatus));
        return PaginaResposta.de(cafeRepository.findAll(spec, pageable), cafeMapper::paraResumo);
    }

    @Transactional(readOnly = true)
    public CafeResposta buscarPorSlug(String slug) {
        Cafe cafe = cafeRepository.findBySlug(slug)
                .filter(Cafe::isVisivelNoCatalogo)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Café", slug));
        return cafeMapper.paraRespostaPublica(cafe);
    }

    /** Cafés aprovados de uma fazenda (página da fazenda no site). */
    @Transactional(readOnly = true)
    public List<CafeResumo> listarDaFazenda(Long fazendaId) {
        return cafeRepository.findByFazendaIdAndStatusOrderByNomeAsc(fazendaId, StatusCafe.APROVADO)
                .stream().map(cafeMapper::paraResumo).toList();
    }

    /**
     * Busca um café que pode ser vendido/exibido. Usado pela curadoria e, nas próximas fases,
     * pela caixa e pelos pedidos.
     *
     * @throws RecursoNaoEncontradoException se o café não existir
     */
    @Transactional(readOnly = true)
    public Cafe buscarEntidade(Long id) {
        return cafeRepository.findWithFazendaById(id).orElseThrow(() -> RecursoNaoEncontradoException.de("Café", id));
    }
}
