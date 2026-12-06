package br.com.pingado.compartilhado.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Relógio da aplicação, sempre no fuso de São Paulo.
 *
 * <p>Injetar um {@link Clock} (em vez de chamar {@code LocalDate.now()} direto) permite
 * "congelar o tempo" nos testes — essencial para regras como "renovação no dia 5" e "curadoria do mês".</p>
 */
@Configuration
public class RelogioConfig {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Bean
    public Clock relogio() {
        return Clock.system(FUSO);
    }
}
