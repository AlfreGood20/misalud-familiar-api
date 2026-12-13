package io.github.alfregood20.apigestorfamiliarmedico.configuration;

import io.github.alfregood20.apigestorfamiliarmedico.exception.UsuarioNoEncontradoException;
import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityFacade {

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

}