package br.com.pingado.compartilhado.excecao;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de erro devolvido pela API. O front pode sempre ler {@code mensagem}
 * para mostrar ao usuário e {@code campos} para marcar os inputs inválidos de um formulário.
 *
 * @param timestamp momento do erro
 * @param status    código HTTP
 * @param erro      nome curto do erro (ex.: "Não encontrado")
 * @param mensagem  mensagem legível para o usuário
 * @param caminho   endpoint chamado
 * @param campos    erros de validação por campo (só aparece em erros 400 de validação)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, String> campos
) {
}
