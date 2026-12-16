package io.github.alfregood20.apigestorfamiliarmedico.configuration;

import io.github.alfregood20.apigestorfamiliarmedico.exception.UsuarioNoEncontradoException;
import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.Usuario;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityFacade {

    private final UsuarioRepo usuarioRepo;

    public CustomUserDetails getPrincipal(){
        Authentication auth = SecurityContextHolder.getContext()
                .getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UsuarioNoEncontradoException("Sesión invalida o usuario no autenticado");
        }

        return userDetails;
    }

    public Familia getFamilia(){
        return getPrincipal().getUsuario().getFamilia();
    }

    public Usuario getUsuarioActual(){
        return usuarioRepo.findById(getPrincipal().getId())
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
    }

}