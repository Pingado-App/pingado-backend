package br.com.pingado.cafe.entidade;

/**
 * Como o café é entregue ao cliente. A moagem certa depende do método de preparo:
 *
 * <ul>
 *     <li>{@link #GRAO}: grão inteiro, para quem tem moedor (o café dura mais fresco).</li>
 *     <li>{@link #FILTRO}: moagem média, para coador de papel/pano e cafeteira elétrica.</li>
 *     <li>{@link #ESPRESSO}: moagem fina, para máquina de espresso.</li>
 *     <li>{@link #PRENSA_FRANCESA}: moagem grossa.</li>
 *     <li>{@link #MOKA}: moagem média-fina, para cafeteira italiana.</li>
 * </ul>
 */
public enum Moagem {
    GRAO,
    FILTRO,
    ESPRESSO,
    PRENSA_FRANCESA,
    MOKA
}
