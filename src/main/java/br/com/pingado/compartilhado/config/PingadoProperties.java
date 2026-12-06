package br.com.pingado.compartilhado.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configurações próprias do Pingado, lidas do prefixo {@code pingado} no application.yml.
 *
 * <p>Centralizar aqui evita espalhar {@code @Value} pelo código e deixa claro, em um único
 * lugar, tudo o que a aplicação espera receber por variável de ambiente.</p>
 *
 * @param frontUrl URL do front-end, usada para montar links nos e-mails (ex.: redefinir senha)
 * @param jwt      configurações dos tokens
 * @param cors     origens autorizadas a chamar a API pelo navegador
 * @param email    configurações de envio de e-mail
 * @param admin    administrador criado automaticamente na primeira subida
 */
@ConfigurationProperties(prefix = "pingado")
public record PingadoProperties(
        String frontUrl,
        Jwt jwt,
        Cors cors,
        Email email,
        Admin admin
) {

    /**
     * @param segredo                 chave HMAC do JWT (mínimo 32 caracteres)
     * @param expiracaoAcessoMinutos  validade do access token
     * @param expiracaoRefreshDias    validade do refresh token
     */
    public record Jwt(String segredo, long expiracaoAcessoMinutos, long expiracaoRefreshDias) {
    }

    /**
     * @param origens lista de origens liberadas (ex.: http://localhost:3000)
     */
    public record Cors(List<String> origens) {
    }

    /**
     * @param habilitado quando {@code false}, os e-mails são apenas registrados no log
     * @param remetente  endereço que aparece como remetente
     */
    public record Email(boolean habilitado, String remetente) {
    }

    /**
     * @param nome  nome do administrador inicial
     * @param email e-mail do administrador inicial (vazio = não cria)
     * @param senha senha do administrador inicial
     */
    public record Admin(String nome, String email, String senha) {
    }
}
