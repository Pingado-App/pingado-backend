package br.com.pingado.usuario.entidade;

/**
 * Perfis de acesso do Pingado.
 *
 * <ul>
 *     <li>{@link #CLIENTE}: compra, assina, presenteia, avalia e favorita cafés.</li>
 *     <li>{@link #PARCEIRO}: representa uma fazenda parceira; cadastra cafés e compra destaque.</li>
 *     <li>{@link #ADMIN}: time do Pingado; aprova parceiros e cafés, monta a curadoria.</li>
 * </ul>
 */
public enum Perfil {
    CLIENTE,
    PARCEIRO,
    ADMIN
}
