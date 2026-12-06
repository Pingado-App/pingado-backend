package br.com.pingado.curadoria.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.service.CafeConsultaService;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.curadoria.dto.CuradoriaResposta;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.entidade.CuradoriaCafe;
import br.com.pingado.curadoria.entidade.StatusCuradoria;
import br.com.pingado.curadoria.evento.CuradoriaPublicadaEvento;
import br.com.pingado.curadoria.mapper.CuradoriaMapper;
import br.com.pingado.curadoria.repository.CuradoriaRepository;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.Regiao;
import br.com.pingado.origem.entidade.StatusParceria;
import br.com.pingado.origem.mapper.OrigemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testa a RN07: publicação da curadoria mensal.
 */
@ExtendWith(MockitoExtension.class)
class CuradoriaServiceTest {

    @Mock
    private CuradoriaRepository curadoriaRepository;
    @Mock
    private CafeConsultaService cafeConsultaService;
    @Mock
    private ApplicationEventPublisher eventos;

    private CuradoriaService service;
    private Fazenda fazenda;

    @BeforeEach
    void preparar() {
        Clock relogio = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        CuradoriaMapper mapper = new CuradoriaMapper(new CafeMapper(new OrigemMapper()));
        service = new CuradoriaService(curadoriaRepository, cafeConsultaService, mapper, relogio, eventos);

        Regiao regiao = new Regiao();
        regiao.setId(1L);
        regiao.setNome("Sul de Minas");
        regiao.setEstado("MG");

        fazenda = new Fazenda();
        fazenda.setId(2L);
        fazenda.setNome("Fazenda Boa Vista");
        fazenda.setSlug("fazenda-boa-vista");
        fazenda.setCidade("Carmo de Minas");
        fazenda.setRegiao(regiao);
        fazenda.setStatusParceria(StatusParceria.ATIVA);
    }

    @Test
    void naoPublicaCuradoriaComMenosDeDoisCafes() {
        Curadoria curadoria = rascunho(cafe(1L, StatusCafe.APROVADO));
        when(curadoriaRepository.findById(1L)).thenReturn(Optional.of(curadoria));

        assertThatThrownBy(() -> service.publicar(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("de 2 a 4 cafés");
    }

    @Test
    void naoPublicaComCafeQueSaiuDoCatalogo() {
        Curadoria curadoria = rascunho(cafe(1L, StatusCafe.APROVADO), cafe(2L, StatusCafe.INATIVO));
        when(curadoriaRepository.findById(1L)).thenReturn(Optional.of(curadoria));

        assertThatThrownBy(() -> service.publicar(1L)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void publicaCuradoriaValida() {
        Curadoria curadoria = rascunho(cafe(1L, StatusCafe.APROVADO), cafe(2L, StatusCafe.APROVADO));
        when(curadoriaRepository.findById(1L)).thenReturn(Optional.of(curadoria));

        CuradoriaResposta resposta = service.publicar(1L);

        assertThat(resposta.status()).isEqualTo(StatusCuradoria.PUBLICADA);
        assertThat(resposta.publicadaEm()).isNotNull();
        assertThat(resposta.cafes()).hasSize(2);
        verify(eventos).publishEvent(any(CuradoriaPublicadaEvento.class)); // RN08
    }

    @Test
    void naoEditaCuradoriaJaPublicada() {
        Curadoria curadoria = rascunho(cafe(1L, StatusCafe.APROVADO), cafe(2L, StatusCafe.APROVADO));
        curadoria.setStatus(StatusCuradoria.PUBLICADA);
        when(curadoriaRepository.findById(1L)).thenReturn(Optional.of(curadoria));

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já foi publicada");
    }

    // ------------------------------------------------------------------ apoio

    private Curadoria rascunho(Cafe... cafes) {
        Curadoria curadoria = new Curadoria();
        curadoria.setId(1L);
        curadoria.setMesReferencia(YearMonth.of(2026, 12));
        curadoria.setTema("Do Paraná à Chapada");
        curadoria.setTextoCurador("Texto do curador");
        int ordem = 1;
        for (Cafe cafe : cafes) {
            curadoria.getCafes().add(new CuradoriaCafe(curadoria, cafe, ordem++));
        }
        return curadoria;
    }

    private Cafe cafe(Long id, StatusCafe status) {
        Cafe cafe = new Cafe();
        cafe.setId(id);
        cafe.setNome("Café " + id);
        cafe.setSlug("cafe-" + id);
        cafe.setFazenda(fazenda);
        cafe.setVariedade("Catuaí Amarelo");
        cafe.setProcesso(Processo.NATURAL);
        cafe.setNivelTorra(NivelTorra.MEDIA);
        cafe.setDescricao("Descrição");
        cafe.setPrecoPacote(new BigDecimal("54.90"));
        cafe.setEstoque(10);
        cafe.setDocura(4);
        cafe.setAcidez(2);
        cafe.setCorpo(4);
        cafe.setTipo(TipoCafe.CASA);
        cafe.setStatus(status);
        return cafe;
    }
}
