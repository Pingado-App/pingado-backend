package br.com.pingado.cafe.entidade;

/**
 * Origem comercial do café.
 *
 * <ul>
 *     <li>{@link #CASA}: café da marca Pingado (cadastrado pelo admin, fazenda da casa).</li>
 *     <li>{@link #PARCEIRO}: café de uma fazenda parceira; passa por aprovação e gera comissão.</li>
 * </ul>
 */
public enum TipoCafe {
    CASA,
    PARCEIRO
}
