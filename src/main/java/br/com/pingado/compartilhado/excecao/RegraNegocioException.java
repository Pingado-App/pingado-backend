package br.com.pingado.compartilhado.excecao;

/**
 * Lançada quando uma regra de negócio impede a operação
 * (ex.: curadoria com menos de 2 cafés, parceiro com parceria pendente cadastrando café).
 * Vira resposta HTTP 422 (Unprocessable Entity): a requisição está bem formada,
 * mas não pode ser atendida no estado atual do sistema.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
