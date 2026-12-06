package br.com.pingado.compartilhado.excecao;

/**
 * Lançada quando um refresh token ou token de recuperação de senha é inválido,
 * expirado ou já foi usado. Vira resposta HTTP 401.
 */
public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException(String mensagem) {
        super(mensagem);
    }
}
