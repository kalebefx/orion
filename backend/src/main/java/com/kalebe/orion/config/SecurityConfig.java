package com.kalebe.orion.config;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Quem pode chamar o quê (RF02, RF05, RNF03).
 *
 * Toda requisição passa por aqui ANTES de chegar no controller:
 * 1. Rotas públicas (cadastro, login, health, Swagger) passam direto.
 * 2. As outras precisam do header "Authorization: Bearer <token>".
 *    O Spring confere a assinatura e a validade do token com o JwtDecoder (JwtConfig).
 * 3. Sem token, ou com token inválido ou vencido: 401, e o controller nem é chamado.
 */
@Configuration
public class SecurityConfig {

    /** Rotas que não exigem token (docs/api.md). Os caminhos são sem o /api/v1. */
    private static final String[] ROTAS_PUBLICAS = {
            "/auth/cadastro",
            "/auth/login",
            "/health",
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
            "/error"
    };

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // CSRF protege sites com sessão em cookie. A API usa token no header, então não precisa.
                .csrf(csrf -> csrf.disable())
                // Usa o CorsConfigurationSource abaixo.
                .cors(cors -> { })
                // Sem sessão no servidor: cada requisição se identifica pelo próprio token (RNF06).
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // pré-verificação do CORS
                        .requestMatchers(ROTAS_PUBLICAS).permitAll()
                        .anyRequest().authenticated())
                // "Resource server": lê o token do header Authorization e confere com o JwtDecoder.
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> { })
                        .authenticationEntryPoint(responder401()))
                .exceptionHandling(erros -> erros.authenticationEntryPoint(responder401()))
                .build();
    }

    /**
     * Sem token ou com token inválido: 401 no mesmo formato de erro do resto da API (Problem Details).
     * Isto roda antes do controller, por isso não passa pelo TratadorGlobalDeErros.
     */
    private AuthenticationEntryPoint responder401() {
        return (request, response, excecao) -> escreverProblema(response);
    }

    private static void escreverProblema(jakarta.servlet.http.HttpServletResponse response) throws IOException {
        response.setStatus(401);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"title":"Não autorizado","status":401,\
                "detail":"Faça login para continuar. O token está ausente, é inválido ou venceu."}""");
    }

    /**
     * CORS: o navegador só deixa o front (outro endereço) chamar a API se ela permitir.
     * Libera só os endereços de orion.cors.origens: o front local e, em produção, o domínio do Cloudflare.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${orion.cors.origens:http://localhost:5173,http://localhost:3000}") List<String> origens) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origens);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Location"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
