package com.inventario.usuario;

import com.inventario.error.ConflictoException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder cifrador;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder cifrador) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
    }

    public List<UsuarioResponse> listar() {
        return repositorio.findAll(Sort.by("nombre")).stream()
                .map(UsuarioResponse::de)
                .toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (repositorio.existsByNombre(datos.nombre())) {
            throw new ConflictoException("Ya existe el usuario " + datos.nombre());
        }
        Usuario usuario = new Usuario(datos.nombre(), cifrador.encode(datos.clave()), datos.rol());
        return UsuarioResponse.de(repositorio.save(usuario));
    }
}
