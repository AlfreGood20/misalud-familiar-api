package io.github.alfregood20.apigestorfamiliarmedico.usuario;

import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.enums.RolEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepo extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);
    Boolean existsByCorreo(String correo);

    List<Usuario> findByFamiliaAndRolOrderByFechaRegistroDesc(Familia familia, RolEnum rol);
    Optional<Usuario> findByIdAndFamiliaAndRol(Long id, Familia familia, RolEnum rol);

    boolean existsByGoogleId(String googleId);

    @NonNull
    Optional<Usuario> findByGoogleId(String googleId);
}