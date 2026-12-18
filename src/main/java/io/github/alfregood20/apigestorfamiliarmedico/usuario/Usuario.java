package io.github.alfregood20.apigestorfamiliarmedico.usuario;

import io.github.alfregood20.apigestorfamiliarmedico.auth.enums.ProveedorAuthEnum;
import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.enums.EstadoUsuarioEnum;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.enums.RolEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Usuario {

    @Id
    @Column(name = "id_usuario")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_familia", nullable = false)
    private Familia familia;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "apellido_paterno", nullable = true)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", nullable = true)
    private String apellidoMaterno;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(length = 20, nullable = true)
    private String telefono;

    @Column(name = "contrasena_hash", nullable = true)
    private String contrasenaHash;

    @Column(name = "foto_perfil", length = 500, nullable = true)
    private String fotoPerfil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolEnum rol;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoUsuarioEnum estado = EstadoUsuarioEnum.ACTIVO;

    @Column(name = "id_google", nullable = true, unique = true)
    private String googleId;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "proveedor_auth", nullable = false)
    private ProveedorAuthEnum proveedorAuth = ProveedorAuthEnum.LOCAL;

    @CreationTimestamp
    @Column(nullable = false, updatable = false, name = "fecha_registro")
    private LocalDateTime fechaRegistro;
}