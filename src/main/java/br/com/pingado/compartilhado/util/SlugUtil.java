package br.com.pingado.compartilhado.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Gera "slugs": versões de um nome próprias para URL.
 * Exemplo: "Fazenda Santa Rita — Catuaí Amarelo" vira {@code fazenda-santa-rita-catuai-amarelo}.
 *
 * <p>O front usa o slug nas rotas ({@code /cafes/catuai-amarelo}), o que deixa as URLs
 * legíveis e melhores para SEO.</p>
 */
public final class SlugUtil {

    private SlugUtil() {
    }

    /**
     * Transforma um texto em slug: sem acentos, minúsculo e com hífens.
     *
     * @param texto texto original
     * @return slug correspondente
     */
    public static String gerar(String texto) {
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }

    /**
     * Gera um slug único, acrescentando "-2", "-3"... enquanto o slug já estiver em uso.
     *
     * @param texto    texto original
     * @param jaExiste função que diz se um slug já está ocupado
     * @return slug livre
     */
    public static String gerarUnico(String texto, Predicate<String> jaExiste) {
        String base = gerar(texto);
        String candidato = base;
        int sufixo = 2;
        while (jaExiste.test(candidato)) {
            candidato = base + "-" + sufixo++;
        }
        return candidato;
    }
}
