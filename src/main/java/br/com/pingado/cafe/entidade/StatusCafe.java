package br.com.pingado.cafe.entidade;

/**
 * Ciclo de vida de um café no catálogo.
 *
 * <pre>
 * Café de parceiro:  RASCUNHO → PENDENTE_APROVACAO → APROVADO
 *                                        ↓
 *                                    REPROVADO → (ajusta) → PENDENTE_APROVACAO
 * Café da casa:      nasce APROVADO
 * Qualquer café:     APROVADO → INATIVO (sai do catálogo; o admin pode reativar)
 * </pre>
 *
 * Só cafés {@link #APROVADO} aparecem no catálogo (RN02).
 */
public enum StatusCafe {
    RASCUNHO,
    PENDENTE_APROVACAO,
    APROVADO,
    REPROVADO,
    INATIVO
}
