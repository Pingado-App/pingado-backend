package br.com.pingado.pedido.entidade;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * RN27: transições permitidas do pedido.
 */
class StatusPedidoTest {

    @Test
    void segueOFluxoNormal() {
        assertThat(StatusPedido.AGUARDANDO_PAGAMENTO.podeIrPara(StatusPedido.PAGO)).isTrue();
        assertThat(StatusPedido.PAGO.podeIrPara(StatusPedido.EM_PREPARACAO)).isTrue();
        assertThat(StatusPedido.EM_PREPARACAO.podeIrPara(StatusPedido.ENVIADO)).isTrue();
        assertThat(StatusPedido.ENVIADO.podeIrPara(StatusPedido.ENTREGUE)).isTrue();
    }

    @Test
    void naoPulaEtapasNemCancelaDepoisDeEnviado() {
        assertThat(StatusPedido.AGUARDANDO_PAGAMENTO.podeIrPara(StatusPedido.ENVIADO)).isFalse();
        assertThat(StatusPedido.PAGO.podeIrPara(StatusPedido.ENTREGUE)).isFalse();
        assertThat(StatusPedido.ENVIADO.podeIrPara(StatusPedido.CANCELADO)).isFalse();
        assertThat(StatusPedido.ENTREGUE.podeIrPara(StatusPedido.CANCELADO)).isFalse();
        assertThat(StatusPedido.CANCELADO.podeIrPara(StatusPedido.PAGO)).isFalse();
    }
}
