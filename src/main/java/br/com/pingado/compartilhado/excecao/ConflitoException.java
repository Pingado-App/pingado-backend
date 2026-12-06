package br.com.pingado.compartilhado.excecao;

/**
 * Lançada quando a operação conflita com um dado já existente
 * (ex.: e-mail já cadastrado, região com o mesmo nome). Vira resposta HTTP 409.
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
