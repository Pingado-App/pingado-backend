package br.com.pingado.compartilhado.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Interruptor de "repair" do Flyway, desligado por padrão.
 *
 * <p>Quando uma migration que já rodou no banco é alterada, o Flyway trava a subida com
 * "Migration checksum mismatch". Com {@code pingado.flyway.reparar=true} (no .env), o back roda
 * {@code repair()} antes do {@code migrate()}: atualiza as assinaturas no histórico para as dos
 * arquivos atuais e segue com as migrations pendentes.</p>
 *
 * <p>Use uma vez e desligue: deixar ligado esconderia mudanças acidentais em migrations antigas.</p>
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "pingado.flyway.reparar", havingValue = "true")
public class FlywayReparoConfig {

    @Bean
    public FlywayMigrationStrategy repararAntesDeMigrar() {
        return flyway -> {
            log.warn("pingado.flyway.reparar=true: rodando Flyway repair antes das migrations. "
                    + "Desligue depois desta subida.");
            flyway.repair();
            flyway.migrate();
        };
    }
}
