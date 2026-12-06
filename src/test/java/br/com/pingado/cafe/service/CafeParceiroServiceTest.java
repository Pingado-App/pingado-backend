package br.com.pingado.cafe.service;

import br.com.pingado.cafe.dto.CafeRequisicao;
import br.com.pingado.cafe.dto.CafeResposta;
import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.CategoriaNota;
import br.com.pingado.cafe.entidade.NivelTorra;
import br.com.pingado.cafe.entidade.NotaSensorial;
import br.com.pingado.cafe.entidade.Processo;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.mapper.CafeMapper;
import br.com.pingado.cafe.repository.CafeRepository;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.Regiao;
import br.com.pingado.origem.entidade.StatusParceria;
import br.com.pingado.origem.mapper.OrigemMapper;
import br.com.pingado.origem.service.FazendaService;
import br.com.pingado.usuario.entidade.Perfil;
import br.com.pingado.usuario.entidade.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

/**
 * Testa as regras RN01 e RN03 dos cafés de parceiros.
 */
@ExtendWith(MockitoExtension.class)
class CafeParceiroServiceTest {

    @Mock
    private CafeRepository cafeRepository;
    @Mock
    private FazendaService fazendaService;
    @Mock
    private NotaSensorialService notaSensorialService;

    private CafeParceiroService service;
    private Usuario parceiro;
    private Fazenda fazenda;
    private NotaSensorial chocolate;

    @BeforeEach
    void preparar() {
        service = new CafeParceiroService(cafeRepository, new CafeMapper(new OrigemMapper()),
                fazendaService, notaSensorialService);

        parceiro = new Usuario("Helena Moretti", "santarita@pingado.dev", "hash", null, Perfil.PARCEIRO);
        parceiro.setId(10L);

        Regiao regiao = new Regiao();
        regiao.setId(1L);
        regiao.setNome("Norte do Paraná");
        regiao.setEstado("PR");

        fazenda = new Fazenda();
        fazenda.setId(5L);
        fazenda.setNome("Fazenda Santa Rita");
        fazenda.setSlug("fazenda-santa-rita");
        fazenda.setCidade("Cornélio Procópio");
        fazenda.setRegiao(regiao);
        fazenda.setParceiro(parceiro);
        fazenda.setStatusParceria(StatusParceria.ATIVA);

        chocolate = new NotaSensorial();
        chocolate.setId(1L);
        chocolate.setNome("chocolate");
        chocolate.setCategoria(CategoriaNota.CHOCOLATE);
    }

    @Test
    void rn01_naoPermiteCadastrarCafeComParceriaPendente() {
        fazenda.setStatusParceria(StatusParceria.PENDENTE);
        when(fazendaService.buscarDoParceiro(parceiro)).thenReturn(fazenda);

        assertThatThrownBy(() -> service.criar(parceiro, requisicao(Processo.NATURAL, "62.90", 80)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("em análise");
        verify(cafeRepository, never()).save(any());
    }

    @Test
    void rn03_mudarSoPrecoEEstoqueMantemCafeAprovado() {
        Cafe cafe = cafeAprovado();
        prepararEdicao(cafe);

        CafeResposta resposta = service.atualizar(parceiro, 1L, requisicao(Processo.NATURAL, "69.90", 40));

        assertThat(resposta.status()).isEqualTo(StatusCafe.APROVADO);
        assertThat(resposta.precoPacote()).isEqualByComparingTo("69.90");
        assertThat(resposta.estoque()).isEqualTo(40);
    }

    @Test
    void rn03_mudarProcessoDevolveCafeParaAnalise() {
        Cafe cafe = cafeAprovado();
        prepararEdicao(cafe);

        CafeResposta resposta = service.atualizar(parceiro, 1L, requisicao(Processo.HONEY, "62.90", 80));

        assertThat(resposta.status()).isEqualTo(StatusCafe.PENDENTE_APROVACAO);
    }

    // ------------------------------------------------------------------ apoio

    private void prepararEdicao(Cafe cafe) {
        when(fazendaService.buscarDoParceiro(parceiro)).thenReturn(fazenda);
        when(cafeRepository.findWithFazendaById(1L)).thenReturn(Optional.of(cafe));
        when(notaSensorialService.buscarTodas(List.of(1L))).thenReturn(List.of(chocolate));
    }

    private Cafe cafeAprovado() {
        Cafe cafe = new Cafe();
        cafe.setId(1L);
        cafe.setNome("Santa Rita Bourbon Vermelho");
        cafe.setSlug("fazenda-santa-rita-bourbon-vermelho");
        cafe.setFazenda(fazenda);
        cafe.setVariedade("Bourbon Vermelho");
        cafe.setProcesso(Processo.NATURAL);
        cafe.setNivelTorra(NivelTorra.MEDIA);
        cafe.setPontuacaoSca(new BigDecimal("85.5"));
        cafe.setAltitude(750);
        cafe.setSafra("2025");
        cafe.setDescricao("Chocolate ao leite e caramelo.");
        cafe.setPrecoPacote(new BigDecimal("62.90"));
        cafe.setPesoGramas(250);
        cafe.setEstoque(80);
        cafe.setDocura(4);
        cafe.setAcidez(3);
        cafe.setCorpo(4);
        cafe.setTipo(TipoCafe.PARCEIRO);
        cafe.setStatus(StatusCafe.APROVADO);
        cafe.getNotasSensoriais().add(chocolate);
        return cafe;
    }

    private CafeRequisicao requisicao(Processo processo, String preco, int estoque) {
        return new CafeRequisicao(null, "Santa Rita Bourbon Vermelho", "Bourbon Vermelho", processo,
                NivelTorra.MEDIA, new BigDecimal("85.5"), 750, "2025", "Chocolate ao leite e caramelo.",
                new BigDecimal(preco), 250, estoque, 4, 3, 4, List.of(1L), List.of());
    }
}
