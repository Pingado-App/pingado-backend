package br.com.pingado.pedido.entidade;

import java.util.Set;

/**
 * Ciclo de vida do pedido (RN27):
 *
 * <pre>
 * AGUARDANDO_PAGAMENTO → PAGO → EM_PREPARACAO → ENVIADO → ENTREGUE
 *          ↓               ↓          ↓
 *      CANCELADO       CANCELADO  CANCELADO     (depois de enviado, não cancela mais)
 * </pre>
 */
public enum StatusPedido {
    AGUARDANDO_PAGAMENTO,
    PAGO,
    EM_PREPARACAO,
    ENVIADO,
    ENTREGUE,
    CANCELADO;

    /**
     * Diz se é permitido ir deste status para {@code destino}.
     * Centralizar as transições aqui evita "pulos" como AGUARDANDO_PAGAMENTO → ENTREGUE.
     */
    public boolean podeIrPara(StatusPedido destino) {
        return switch (this) {
            case AGUARDANDO_PAGAMENTO -> Set.of(PAGO, CANCELADO).contains(destino);
            case PAGO -> Set.of(EM_PREPARACAO, CANCELADO).contains(destino);
            case EM_PREPARACAO -> Set.of(ENVIADO, CANCELADO).contains(destino);
            case ENVIADO -> destino == ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }

    /** Pedidos nestes status já tiveram o estoque baixado. */
    public boolean estoqueBaixado() {
        return this == PAGO || this == EM_PREPARACAO || this == ENVIADO || this == ENTREGUE;
    }
}
