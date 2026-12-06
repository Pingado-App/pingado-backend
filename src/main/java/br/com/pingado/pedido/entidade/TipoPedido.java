package br.com.pingado.pedido.entidade;

/**
 * Origem do pedido.
 *
 * <ul>
 *     <li>{@link #ASSINATURA}: gerado pela assinatura da curadoria (todo dia 5, ou na adesão/resgate).</li>
 *     <li>{@link #CAIXA}: compra avulsa do "Monte sua caixa".</li>
 * </ul>
 */
public enum TipoPedido {
    ASSINATURA,
    CAIXA
}
