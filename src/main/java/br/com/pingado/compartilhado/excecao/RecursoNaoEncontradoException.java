package br.com.pingado.compartilhado.excecao;

/**
 * Lançada quando um recurso procurado não existe (ou não é visível para quem pediu).
 * Vira resposta HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Atalho para a mensagem padrão "X não encontrado(a) com id N".
     *
     * @param recurso nome do recurso (ex.: "Café")
     * @param id      identificador procurado
     * @return a exceção pronta para ser lançada
     */
    public static RecursoNaoEncontradoException de(String recurso, Object id) {
        return new RecursoNaoEncontradoException(recurso + " não encontrado(a): " + id);
    }
}
