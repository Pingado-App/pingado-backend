package br.com.pingado.curadoria.entidade;

/**
 * Situação de uma curadoria mensal.
 * Enquanto RASCUNHO, o admin monta e edita; depois de PUBLICADA, ela fica visível e não muda mais.
 */
public enum StatusCuradoria {
    RASCUNHO,
    PUBLICADA
}
