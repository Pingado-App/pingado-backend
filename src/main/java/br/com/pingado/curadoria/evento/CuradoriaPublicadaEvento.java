package br.com.pingado.curadoria.evento;

/**
 * Publicado quando o admin publica a curadoria do mês.
 * O domínio de assinatura escuta e avisa os assinantes por e-mail (RN08).
 *
 * @param mes "AAAA-MM"
 */
public record CuradoriaPublicadaEvento(Long curadoriaId, String mes, String tema, String textoCurador) {
}
