package br.com.pingado.caixa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * RN19 a RN21: limites da caixa, desconto progressivo e frete.
 */
class CalculadoraCaixaTest {

    private final CalculadoraCaixa calculadora = new CalculadoraCaixa();

    @ParameterizedTest(name = "{0} pacotes = {1}% de desconto")
    @CsvSource({"1, 0.00", "2, 0.00", "3, 5.00", "4, 10.00", "5, 15.00", "6, 15.00"})
    void descontoProgressivo(int pacotes, String percentual) {
        assertThat(calculadora.percentualDesconto(pacotes)).isEqualByComparingTo(percentual);
    }

    @Test
    void indicaQuantoFaltaParaOProximoDesconto() {
        assertThat(calculadora.pacotesParaProximoDesconto(2)).isEqualTo(1);
        assertThat(calculadora.proximoPercentual(2)).isEqualByComparingTo("5.00");
        assertThat(calculadora.pacotesParaProximoDesconto(4)).isEqualTo(1);
        assertThat(calculadora.proximoPercentual(4)).isEqualByComparingTo("15.00");
        assertThat(calculadora.pacotesParaProximoDesconto(6)).isZero();
        assertThat(calculadora.proximoPercentual(6)).isNull();
    }

    @Test
    void freteGratisAPartirDe150() {
        assertThat(calculadora.frete(new BigDecimal("149.99"), 3)).isEqualByComparingTo("14.90");
        assertThat(calculadora.frete(new BigDecimal("150.00"), 3)).isEqualByComparingTo("0.00");
        assertThat(calculadora.faltaParaFreteGratis(new BigDecimal("120.00"))).isEqualByComparingTo("30.00");
    }

    @Test
    void caixaPrecisaTerDe2a6Pacotes() {
        assertThat(calculadora.podeFechar(1)).isFalse();
        assertThat(calculadora.podeFechar(2)).isTrue();
        assertThat(calculadora.podeFechar(6)).isTrue();
        assertThat(calculadora.podeFechar(7)).isFalse();
    }
}
