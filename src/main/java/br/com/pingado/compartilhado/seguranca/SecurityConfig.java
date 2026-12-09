package br.com.pingado.compartilhado.seguranca;

import br.com.pingado.compartilhado.config.PingadoProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuração central de segurança.
 *
 * <ul>
 *     <li><b>Stateless</b>: não há sessão no servidor; cada requisição traz o JWT.</li>
 *     <li><b>Rotas públicas</b>: autenticação, catálogo, origem, curadoria, planos, página do presente e Swagger.</li>
 *     <li><b>/api/v1/admin/**</b>: só ADMIN. <b>/api/v1/parceiro/**</b>: só PARCEIRO.</li>
 *     <li>Assinaturas, caixa, pedidos, presentes e pagamentos: só CLIENTE.</li>
 *     <li>Todo o resto exige estar logado.</li>
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] ROTAS_PUBLICAS_GET = {
            "/api/v1/cafes/**",
            "/api/v1/notas-sensoriais",
            "/api/v1/regioes/**",
            "/api/v1/fazendas/**",
            "/api/v1/curadorias/**",
            "/api/v1/cafe-da-semana",
            "/api/v1/planos",
            "/api/v1/presentes/resgate/**"
    };

    /** Rotas de compra: só clientes compram, assinam e presenteiam. */
    private static final String[] ROTAS_CLIENTE = {
            "/api/v1/assinaturas/**",
            "/api/v1/avaliacoes/**",
            "/api/v1/caixa/**",
            "/api/v1/pedidos/**",
            "/api/v1/presentes/**",
            "/api/v1/pagamentos/**"
    };

    private static final String[] ROTAS_DOCUMENTACAO = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    private final JwtAuthFilter jwtAuthFilter;
    private final RespostaErroSeguranca respostaErroSeguranca;
    private final UsuarioDetailsService usuarioDetailsService;
    private final PingadoProperties propriedades;

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(ROTAS_DOCUMENTACAO).permitAll()
                        .requestMatchers(HttpMethod.GET, ROTAS_PUBLICAS_GET).permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/parceiro/**").hasRole("PARCEIRO")
                        .requestMatchers(ROTAS_CLIENTE).hasRole("CLIENTE")
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respostaErroSeguranca)
                        .accessDeniedHandler(respostaErroSeguranca))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * O {@link JwtAuthFilter} é um {@code @Component}, e o Spring Boot registraria ele sozinho
     * como filtro global do servidor. Desligamos esse registro para que ele rode só dentro
     * da cadeia de segurança, no ponto definido acima.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthFilter> desligarRegistroAutomaticoDoJwtFilter(JwtAuthFilter filtro) {
        FilterRegistrationBean<JwtAuthFilter> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }

    /** BCrypt: algoritmo lento de propósito, o que dificulta ataques de força bruta. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Gerenciador usado no login para conferir e-mail e senha. */
    @Bean
    public AuthenticationManager authenticationManager(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provedor = new DaoAuthenticationProvider(usuarioDetailsService);
        provedor.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provedor);
    }

    /** Libera o front (ex.: Next.js em localhost:3000) a chamar a API pelo navegador. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(propriedades.cors().origens());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", config);
        return fonte;
    }
}
