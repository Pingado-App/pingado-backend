package br.com.pingado.cafe.entidade;

/**
 * Como o fruto do café é tratado depois da colheita. Muda bastante o sabor.
 *
 * <ul>
 *     <li>{@link #NATURAL}: seca com a fruta inteira; tende a ser mais doce e frutado, com mais corpo.</li>
 *     <li>{@link #LAVADO}: a polpa é removida antes da secagem; xícara limpa e acidez brilhante.</li>
 *     <li>{@link #HONEY}: parte da polpa (mucilagem) fica no grão; meio-termo entre os dois, bem doce.</li>
 *     <li>{@link #FERMENTADO}: fermentação controlada; sabores intensos e exóticos.</li>
 * </ul>
 */
public enum Processo {
    NATURAL,
    LAVADO,
    HONEY,
    FERMENTADO
}
