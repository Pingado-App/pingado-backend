package br.com.pingado.pedido.dto;

import br.com.pingado.pagamento.dto.PagamentoResumo;
import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Pedido completo.
 *
 * @param numero        número amigável, ex.: "PG-000042"
 * @param curadoriaMes  "AAAA-MM" da curadoria (só em pedidos de assinatura)
 * @param pagamento     último pagamento; use {@code pagamento.id} para simular
 */
public record PedidoResposta(
        Long id,
        String numero,
        TipoPedido tipo,
        StatusPedido status,
        List<ItemPedidoResposta> itens,
        int quantidadePacotes,
        EnderecoEntregaResposta enderecoEntrega,
        BigDecimal subtotal,
        BigDecimal percentualDesconto,
        BigDecimal desconto,
        BigDecimal frete,
        BigDecimal total,
        String codigoRastreio,
        String curadoriaMes,
        Long assinaturaId,
        String clienteNome,
        LocalDateTime criadoEm,
        LocalDateTime pagoEm,
        LocalDateTime enviadoEm,
        LocalDateTime entregueEm,
        LocalDateTime canceladoEm,
        String motivoCancelamento,
        PagamentoResumo pagamento
) {
}
