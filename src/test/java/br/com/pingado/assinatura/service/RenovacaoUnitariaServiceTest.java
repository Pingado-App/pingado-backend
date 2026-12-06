package br.com.pingado.assinatura.service;

import br.com.pingado.assinatura.entidade.Assinatura;
import br.com.pingado.assinatura.entidade.OrigemAssinatura;
import br.com.pingado.assinatura.entidade.StatusAssinatura;
import br.com.pingado.assinatura.repository.AssinaturaRepository;
import br.com.pingado.curadoria.repository.CuradoriaRepository;
import br.com.pingado.notificacao.NotificacaoService;
import br.com.pingado.pagamento.service.PagamentoService;
import br.com.pingado.pedido.service.GeradorPedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * RN15 e RN26 na renovação: pular mês, pausa e fim do presente — casos em que nenhum pedido é gerado.
 */
@ExtendWith(MockitoExtension.class)
class RenovacaoUnitariaServiceTest {

    @Mock
    private AssinaturaRepository assinaturaRepository;
    @Mock
    private CuradoriaRepository curadoriaRepository;
    @Mock
    private GeradorPedidoService geradorPedidoService;
    @Mock
    private PagamentoService pagamentoService;
    @Mock
    private NotificacaoService notificacaoService;

    private RenovacaoUnitariaService service;

    @BeforeEach
    void preparar() {
        service = new RenovacaoUnitariaService(assinaturaRepository, curadoriaRepository, geradorPedidoService,
                pagamentoService, notificacaoService);
    }

    @Test
    void pularMesNaoGeraPedidoEAvancaAData() {
        Assinatura assinatura = assinatura(StatusAssinatura.ATIVA);
        assinatura.setPularProximoMes(true);
        when(assinaturaRepository.findById(1L)).thenReturn(Optional.of(assinatura));

        RenovacaoUnitariaService.Desfecho desfecho = service.processar(1L, 99L);

        assertThat(desfecho).isEqualTo(RenovacaoUnitariaService.Desfecho.PULADA);
        assertThat(assinatura.isPularProximoMes()).isFalse();
        assertThat(assinatura.getProximaRenovacao()).isEqualTo(LocalDate.of(2027, 2, 5));
        verify(geradorPedidoService, never()).gerarDeAssinatura(any(), any(), anyBoolean());
    }

    @Test
    void pausadaContinuaEmPausaAteAData() {
        Assinatura assinatura = assinatura(StatusAssinatura.PAUSADA);
        assinatura.setPausadaAte(LocalDate.of(2027, 3, 5));
        when(assinaturaRepository.findById(1L)).thenReturn(Optional.of(assinatura));

        RenovacaoUnitariaService.Desfecho desfecho = service.processar(1L, 99L);

        assertThat(desfecho).isEqualTo(RenovacaoUnitariaService.Desfecho.EM_PAUSA);
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.PAUSADA);
        assertThat(assinatura.getProximaRenovacao()).isEqualTo(LocalDate.of(2027, 2, 5));
    }

    @Test
    void presenteSemMesesRestantesEncerra() {
        Assinatura assinatura = assinatura(StatusAssinatura.ATIVA);
        assinatura.setOrigem(OrigemAssinatura.PRESENTE);
        assinatura.setMesesRestantes(0);
        when(assinaturaRepository.findById(1L)).thenReturn(Optional.of(assinatura));

        RenovacaoUnitariaService.Desfecho desfecho = service.processar(1L, 99L);

        assertThat(desfecho).isEqualTo(RenovacaoUnitariaService.Desfecho.ENCERRADA);
        assertThat(assinatura.getStatus()).isEqualTo(StatusAssinatura.ENCERRADA);
    }

    private Assinatura assinatura(StatusAssinatura status) {
        Assinatura assinatura = new Assinatura();
        assinatura.setId(1L);
        assinatura.setStatus(status);
        assinatura.setOrigem(OrigemAssinatura.COMPRA);
        assinatura.setProximaRenovacao(LocalDate.of(2027, 1, 5));
        return assinatura;
    }
}
