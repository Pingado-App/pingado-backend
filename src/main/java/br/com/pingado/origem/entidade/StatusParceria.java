package br.com.pingado.origem.entidade;

/**
 * Situação de uma fazenda no Pingado.
 *
 * <ul>
 *     <li>{@link #PENDENTE}: parceiro se cadastrou e aguarda aprovação do admin.</li>
 *     <li>{@link #ATIVA}: fazenda aprovada; seus cafés aprovados aparecem no catálogo.
 *         Fazendas da casa (sem parceiro) já nascem ativas.</li>
 *     <li>{@link #SUSPENSA}: parceria suspensa; os cafés somem do catálogo.</li>
 * </ul>
 */
public enum StatusParceria {
    PENDENTE,
    ATIVA,
    SUSPENSA
}
