package br.com.pingado.assinatura.dto;

import br.com.pingado.cafe.entidade.Moagem;

/**
 * Alterações na assinatura. Todos os campos são opcionais: envie só o que quer mudar.
 * As mudanças valem a partir da próxima renovação.
 *
 * @param planoId novo plano (não vale para assinaturas de presente)
 */
public record AlterarAssinaturaRequisicao(
        Long planoId,
        Moagem moagem,
        Long enderecoId
) {
}
