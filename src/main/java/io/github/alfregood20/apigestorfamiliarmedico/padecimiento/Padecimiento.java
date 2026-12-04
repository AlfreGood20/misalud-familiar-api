package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "padecimientos")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Padecimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_padecimiento")
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @ColumnDefault("'CRONICO'")
    @Column(nullable = false, length = 30)
    private TipoPadecimientoEnum tipo = TipoPadecimientoEnum.CRONICO;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Builder.Default
    @ColumnDefault("TRUE")
    @Column(nullable = false)
    private boolean activo = true;
}
