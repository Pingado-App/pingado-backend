package br.com.pingado.notificacao;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Carrega os templates HTML de {@code resources/emails} e substitui as variáveis {@code {{nome}}}.
 *
 * <p>Os valores são "escapados" (ex.: {@code <} vira {@code &lt;}) para que um nome cadastrado
 * com HTML não quebre ou injete conteúdo no e-mail. Templates ficam em cache após a primeira leitura.</p>
 */
@Service
public class EmailTemplateService {

    private static final String PASTA = "emails/";

    private final Map<String, String> cache = new ConcurrentHashMap<>();

    /**
     * Monta o HTML final do e-mail.
     *
     * @param template  nome do arquivo sem extensão (ex.: "boas-vindas-cliente")
     * @param variaveis valores para as variáveis {@code {{chave}}}
     * @return HTML pronto para envio
     */
    public String renderizar(String template, Map<String, String> variaveis) {
        String html = cache.computeIfAbsent(template, this::carregar);
        for (Map.Entry<String, String> variavel : variaveis.entrySet()) {
            String valor = variavel.getValue() == null ? "" : HtmlUtils.htmlEscape(variavel.getValue());
            html = html.replace("{{" + variavel.getKey() + "}}", valor);
        }
        return html;
    }

    private String carregar(String template) {
        ClassPathResource recurso = new ClassPathResource(PASTA + template + ".html");
        try (InputStream entrada = recurso.getInputStream()) {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Template de e-mail não encontrado: " + template, e);
        }
    }
}
