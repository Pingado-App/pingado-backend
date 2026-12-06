package br.com.pingado.assinatura.entidade;

/**
 * Situação de uma assinatura.
 *
 * <ul>
 *     <li>{@link #AGUARDANDO_PAGAMENTO}: acabou de assinar; vira ATIVA quando o 1º pagamento é aprovado.</li>
 *     <li>{@link #ATIVA}: recebe a curadoria todo mês.</li>
 *     <li>{@link #PAUSADA}: pausa de 1 a 3 meses; reativa sozinha (RN15).</li>
 *     <li>{@link #CANCELADA}: cancelada pelo cliente ou pagamento inicial recusado.</li>
 *     <li>{@link #ENCERRADA}: assinatura de presente que chegou ao fim (RN26).</li>
 * </ul>
 */
public enum StatusAssinatura {
    AGUARDANDO_PAGAMENTO,
    ATIVA,
    PAUSADA,
    CANCELADA,
    ENCERRADA
}
