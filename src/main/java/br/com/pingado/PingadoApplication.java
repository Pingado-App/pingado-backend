package br.com.pingado;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ponto de entrada da API do Pingado.
 *
 * <p>O Pingado é uma plataforma de cafés especiais brasileiros que vende por três caminhos
 * (Assinatura da Curadoria, Monte sua Caixa e Presente) e conecta fazendas parceiras aos clientes.</p>
 *
 * <p>{@link EnableAsync} habilita o envio de e-mails em segundo plano, para que a resposta
 * da API não fique esperando o servidor SMTP. {@link EnableScheduling} liga as rotinas agendadas
 * (renovação das assinaturas no dia 5 e expiração diária dos presentes).</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
@EnableScheduling
public class PingadoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PingadoApplication.class, args);
    }
}
