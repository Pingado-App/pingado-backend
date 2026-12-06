package br.com.pingado.usuario.dto;

/**
 * Endereço devolvido pela API. O CEP vem formatado (00000-000).
 */
public record EnderecoResposta(
        Long id,
        String apelido,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        boolean principal
) {
}
