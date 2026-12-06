package br.com.pingado.pedido.dto;

import br.com.pingado.pedido.entidade.StatusPedido;
import br.com.pingado.pedido.entidade.TipoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Pedido em formato de linha de lista (Meus pedidos / admin).
 *
 * @param miniaturas até 3 fotos dos cafés, para a linha da lista
 */
public record PedidoResumo(
        Long id,
        String numero,
        TipoPedido tipo,
        StatusPedido status,
        int quantidadePacotes,
        BigDecimal total,
        List<String> miniaturas,
        String clienteNome,
        LocalDateTime criadoEm
) {
}
