package br.com.pingado.pedido.service;

import br.com.pingado.cafe.entidade.Cafe;
import br.com.pingado.cafe.entidade.StatusCafe;
import br.com.pingado.cafe.entidade.TipoCafe;
import br.com.pingado.cafe.service.EstoqueService;
import br.com.pingado.compartilhado.excecao.RegraNegocioException;
import br.com.pingado.curadoria.entidade.Curadoria;
import br.com.pingado.curadoria.entidade.CuradoriaCafe;
import br.com.pingado.origem.entidade.Fazenda;
import br.com.pingado.origem.entidade.StatusParceria;
import br.com.pingado.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * RN14: distribuição dos pacotes do plano entre os cafés da curadoria.
 */
@ExtendWith(MockitoExtension.class)
class GeradorPedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    private GeradorPedidoService gerador;
    private Fazenda fazenda;

    @BeforeEach
    void preparar() {
        gerador = new GeradorPedidoService(pedidoRepository, new EstoqueService(), Clock.systemDefaultZone());
        fazenda = new Fazenda();
        fazenda.setStatusParceria(StatusParceria.ATIVA);
        fazenda.setPercentualComissao(new BigDecimal("20.00"));
    }

    @Test
    void planoComMaisPacotesQueCafesVoltaParaOPrimeiro() {
        Cafe a = cafe(1L, 10);
        Cafe b = cafe(2L, 10);
        Curadoria curadoria = curadoria(a, b);

        Map<Cafe, Integer> distribuicao = gerador.distribuir(curadoria, 4);

        assertThat(distribuicao).containsEntry(a, 2).containsEntry(b, 2);
    }

    @Test
    void cafeSemEstoqueEPulado() {
        Cafe semEstoque = cafe(1L, 0);
        Cafe comEstoque = cafe(2L, 10);
        Curadoria curadoria = curadoria(semEstoque, comEstoque);

        Map<Cafe, Integer> distribuicao = gerador.distribuir(curadoria, 2);

        assertThat(distribuicao).doesNotContainKey(semEstoque).containsEntry(comEstoque, 2);
    }

    @Test
    void estoqueAcabaNoMeioDaDistribuicao() {
        Cafe pouco = cafe(1L, 1);
        Cafe muito = cafe(2L, 10);
        Curadoria curadoria = curadoria(pouco, muito);

        Map<Cafe, Integer> distribuicao = gerador.distribuir(curadoria, 4);

        assertThat(distribuicao).containsEntry(pouco, 1).containsEntry(muito, 3);
    }

    @Test
    void semEstoqueSuficienteNaoGeraPedido() {
        Curadoria curadoria = curadoria(cafe(1L, 1));

        assertThatThrownBy(() -> gerador.distribuir(curadoria, 2)).isInstanceOf(RegraNegocioException.class);
    }

    private Curadoria curadoria(Cafe... cafes) {
        Curadoria curadoria = new Curadoria();
        curadoria.setMesReferencia(YearMonth.of(2026, 12));
        int ordem = 1;
        for (Cafe cafe : cafes) {
            curadoria.getCafes().add(new CuradoriaCafe(curadoria, cafe, ordem++));
        }
        return curadoria;
    }

    private Cafe cafe(Long id, int estoque) {
        Cafe cafe = new Cafe();
        cafe.setId(id);
        cafe.setNome("Café " + id);
        cafe.setFazenda(fazenda);
        cafe.setEstoque(estoque);
        cafe.setTipo(TipoCafe.CASA);
        cafe.setStatus(StatusCafe.APROVADO);
        cafe.setPrecoPacote(new BigDecimal("60.00"));
        return cafe;
    }
}
