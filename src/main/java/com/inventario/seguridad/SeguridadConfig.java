package com.inventario.seguridad;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/** Decide quién puede entrar a cada ruta. */
@Configuration
@OpenAPIDefinition(info = @Info(title = "Inventario"), security = @SecurityRequirement(name = "token"))
@SecurityScheme(name = "token", type = SecuritySchemeType.HTTP, scheme = "bearer")
public class SeguridadConfig {

    @Bean
    SecurityFilterChain reglas(HttpSecurity http) throws Exception {
        http
                // No usamos cookies ni sesiones: cada pedido trae su token
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Se aplica la primera regla que coincida, de arriba hacia abajo
                .authorizeHttpRequests(r -> r
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/api/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Reportes y usuarios: solo el administrador
                        .requestMatchers("/api/usuarios/**", "/api/productos/por-reponer").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/movimientos").hasRole("ADMIN")
                        // Ver productos y registrar movimientos: los dos roles
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/movimientos").authenticated()
                        // Todo lo demás, como crear o editar productos: solo el administrador
                        .anyRequest().hasRole("ADMIN"))
                .oauth2ResourceServer(o -> o
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(leerRol()))
                        .authenticationEntryPoint((pedido, respuesta, e) ->
                                responder(respuesta, 401, "Inicia sesión: falta el token o ya no es válido"))
                        .accessDeniedHandler((pedido, respuesta, e) ->
                                responder(respuesta, 403, "Tu rol no permite hacer esto")));
        return http.build();
    }

    /** Saca el rol del token. Spring espera que empiece con "ROLE_". */
    private JwtAuthenticationConverter leerRol() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    private void responder(HttpServletResponse respuesta, int codigo, String mensaje) throws IOException {
        respuesta.setStatus(codigo);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    }
}
