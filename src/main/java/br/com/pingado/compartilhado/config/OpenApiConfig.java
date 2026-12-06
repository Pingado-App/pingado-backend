package br.com.pingado.compartilhado.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI (Swagger UI em {@code /swagger-ui.html}).
 *
 * <p>Registra o esquema de autenticação "bearer" para que seja possível clicar em
 * <b>Authorize</b>, colar o access token e testar os endpoints protegidos direto pelo Swagger.</p>
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI pingadoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pingado API")
                        .version("0.3.0")
                        .description("""
                                API da plataforma Pingado — cafés especiais brasileiros.

                                **Fases entregues:** base, segurança e login; origem (regiões e fazendas), \
                                cafés e curadoria; planos, assinaturas, Monte sua caixa, presente, pedidos \
                                e pagamento simulado.

                                Para testar endpoints protegidos: faça login em `/api/v1/auth/login`, \
                                copie o `accessToken` e clique em **Authorize**.""")
                        .contact(new Contact().name("Daniel Erthal Dapper").url("https://github.com/DanielEDapper")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
