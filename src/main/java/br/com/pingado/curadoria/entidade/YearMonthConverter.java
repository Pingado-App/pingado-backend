package br.com.pingado.curadoria.entidade;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.YearMonth;

/**
 * Salva um {@link YearMonth} (ex.: dezembro/2026) como texto "2026-12" no banco.
 * Texto nesse formato ordena corretamente e é fácil de ler direto na tabela.
 */
@Converter(autoApply = true)
public class YearMonthConverter implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(YearMonth mes) {
        return mes == null ? null : mes.toString();
    }

    @Override
    public YearMonth convertToEntityAttribute(String valor) {
        return valor == null ? null : YearMonth.parse(valor);
    }
}
