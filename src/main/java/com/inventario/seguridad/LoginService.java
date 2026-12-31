package com.inventario.seguridad;

import com.inventario.error.NoAutorizadoException;
import com.inventario.usuario.Usuario;
import com.inventario.usuario.UsuarioRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private static final Duration DURACION = Duration.ofHours(8);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder cifrador;
    private final JwtEncoder firmador;

    public LoginService(UsuarioRepository usuarios, PasswordEncoder cifrador, JwtEncoder firmador) {
        this.usuarios = usuarios;
        this.cifrador = cifrador;
        this.firmador = firmador;
    }

    public LoginResponse entrar(LoginRequest datos) {
        // El mismo mensaje en ambos casos, para no revelar qué usuarios existen
        Usuario usuario = usuarios.findByNombre(datos.nombre())
                .filter(u -> cifrador.matches(datos.clave(), u.getClaveCifrada()))
                .orElseThrow(() -> new NoAutorizadoException("Usuario o clave incorrectos"));
        return new LoginResponse(crearToken(usuario));
    }

    /** El token dice quién es, qué rol tiene y cuándo vence. Va firmado: si lo alteran, no vale. */
    private String crearToken(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(DURACION))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return firmador.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }
}
