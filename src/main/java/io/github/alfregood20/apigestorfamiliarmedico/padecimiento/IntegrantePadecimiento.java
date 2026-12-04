package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.integrante.Integrante;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.EstadoPadecimientoEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "integrante_padecimientos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntegrantePadecimiento {

    @EmbeddedId
    private IntegrantePadecimientoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_integrante", nullable = false)
    @MapsId("idIntegrante")
    private Integrante integrante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_padecimiento", nullable = false)
    @MapsId("idPadecimiento")
    private Padecimiento padecimiento;

    @Column(name = "fecha_diagnostico")
    private LocalDate fechaDiagnostico;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @ColumnDefault("'ACTIVO'")
    @Column(nullable = false, length = 20)
    private EstadoPadecimientoEnum estado = EstadoPadecimientoEnum.ACTIVO;

    @Column(length = 500)
    private String observaciones;

    @CreationTimestamp
    @Column(name = "fecha_registro", updatable = false, nullable = false)
    private LocalDateTime fechaRegistro;
}
