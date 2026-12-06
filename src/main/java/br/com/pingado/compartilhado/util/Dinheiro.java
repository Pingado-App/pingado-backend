package br.com.pingado.compartilhado.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitários de dinheiro. Todo valor monetário do Pingado usa {@link BigDecimal} com 2 casas
 * (nunca {@code double}, que gera erros de arredondamento como 0.1 + 0.2 = 0.30000000000000004).
 */
public final class Dinheiro {

    public static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal CEM = new BigDecimal("100");

    private Dinheiro() {
    }

    /** Arredonda para 2 casas (meio para cima). */
    public static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Calcula {@code percentual}% de {@code valor}. Ex.: percentual(200, 10) = 20.00. */
    public static BigDecimal percentual(BigDecimal valor, BigDecimal percentual) {
        return arredondar(valor.multiply(percentual).divide(CEM, 4, RoundingMode.HALF_UP));
    }

    /** Formata em reais para textos e e-mails: "R$ 109,90". */
    public static String formatar(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.of("pt", "BR")).format(valor).replace(' ', ' ');
    }
}
