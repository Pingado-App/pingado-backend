package br.com.pingado.pedido.dto;

/**
 * Endereço para onde o pedido foi (ou será) enviado. CEP formatado.
 */
public record EnderecoEntregaResposta(
        String destinatario,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf
) {
}
