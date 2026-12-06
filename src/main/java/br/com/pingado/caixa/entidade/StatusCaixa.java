package br.com.pingado.caixa.entidade;

/**
 * Situação da caixa do "Monte sua caixa".
 * Cada cliente tem no máximo uma caixa ABERTA; ao fechar, ela vira um pedido e fica FINALIZADA.
 */
public enum StatusCaixa {
    ABERTA,
    FINALIZADA
}
