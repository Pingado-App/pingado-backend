package br.com.pingado.caixa.service;

import br.com.pingado.compartilhado.util.Dinheiro;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Regras de preço do "Monte sua caixa".
 *
 * <ul>
 *     <li><b>RN19</b>: de 2 a 6 pacotes.</li>
 *     <li><b>RN20</b>: desconto progressivo — 2 pacotes: 0% · 3: 5% · 4: 10% · 5 ou 6: 15%.</li>
 *     <li><b>RN21</b>: frete fixo de R$ 14,90, grátis a partir de R$ 150 (já com desconto).</li>
 * </ul>
 *
 * <p>Fica numa classe separada e sem dependências para ser fácil de testar e para o front
 * receber exatamente os mesmos números que o back usa ao fechar a caixa.</p>
 */
@Component
public class CalculadoraCaixa {

    public static final int MINIMO_PACOTES = 2;
    public static final int MAXIMO_PACOTES = 6;
    public static final BigDecimal FRETE = new BigDecimal("14.90");
    public static final BigDecimal FRETE_GRATIS_A_PARTIR_DE = new BigDecimal("150.00");

    /** Percentual de desconto para a quantidade de pacotes (RN20). */
    public BigDecimal percentualDesconto(int pacotes) {
        if (pacotes >= 5) {
            return new BigDecimal("15.00");
        }
        if (pacotes == 4) {
            return new BigDecimal("10.00");
        }
        if (pacotes == 3) {
            return new BigDecimal("5.00");
        }
        return Dinheiro.ZERO;
    }

    /**
     * Quantos pacotes faltam para a próxima faixa de desconto (0 = já está na faixa máxima).
     * Alimenta o texto "Adicione mais 1 pacote e ganhe 10% de desconto".
     */
    public int pacotesParaProximoDesconto(int pacotes) {
        if (pacotes < 3) {
            return 3 - pacotes;
        }
        if (pacotes < 5) {
            return 1;
        }
        return 0;
    }

    /** Percentual da próxima faixa (ou nulo se já está na máxima). */
    public BigDecimal proximoPercentual(int pacotes) {
        int faltam = pacotesParaProximoDesconto(pacotes);
        return faltam == 0 ? null : percentualDesconto(pacotes + faltam);
    }

    /** Frete sobre o valor já com desconto (RN21). Caixa vazia não tem frete. */
    public BigDecimal frete(BigDecimal valorComDesconto, int pacotes) {
        if (pacotes == 0 || valorComDesconto.compareTo(FRETE_GRATIS_A_PARTIR_DE) >= 0) {
            return Dinheiro.ZERO;
        }
        return FRETE;
    }

    /** Quanto falta para o frete grátis (zero se já é grátis). */
    public BigDecimal faltaParaFreteGratis(BigDecimal valorComDesconto) {
        BigDecimal falta = FRETE_GRATIS_A_PARTIR_DE.subtract(valorComDesconto);
        return falta.signum() > 0 ? Dinheiro.arredondar(falta) : Dinheiro.ZERO;
    }

    public boolean podeFechar(int pacotes) {
        return pacotes >= MINIMO_PACOTES && pacotes <= MAXIMO_PACOTES;
    }
}
