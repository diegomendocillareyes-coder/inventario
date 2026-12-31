package com.inventario.seguridad;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/** Herramientas para cifrar claves y para firmar y leer tokens. */
@Configuration
public class ClaveConfig {

    @Bean
    PasswordEncoder cifrador() {
        return new BCryptPasswordEncoder();
    }

    /**
     * La clave secreta con la que se firman los tokens.
     * Si no defines JWT_SECRET se crea una al azar, y al reiniciar hay que volver a entrar.
     */
    @Bean
    SecretKey claveSecreta(@Value("${JWT_SECRET:}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (secreto.isBlank()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
        } else if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder firmador(SecretKey claveSecreta) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveSecreta));
    }

    @Bean
    JwtDecoder lector(SecretKey claveSecreta) {
        return NimbusJwtDecoder.withSecretKey(claveSecreta).build();
    }
}
