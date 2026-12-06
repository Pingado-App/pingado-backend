package br.com.pingado.presente.entidade;

/**
 * Ciclo de vida de um presente.
 *
 * <pre>
 * AGUARDANDO_PAGAMENTO → ENVIADO (e-mail com o código) → RESGATADO
 *          ↓                    ↓
 *      CANCELADO            EXPIRADO (6 meses sem resgate)
 * </pre>
 */
public enum StatusPresente {
    AGUARDANDO_PAGAMENTO,
    ENVIADO,
    RESGATADO,
    EXPIRADO,
    CANCELADO
}
