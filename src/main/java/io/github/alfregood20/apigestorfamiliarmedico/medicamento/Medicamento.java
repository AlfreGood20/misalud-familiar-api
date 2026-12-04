package io.github.alfregood20.apigestorfamiliarmedico.medicamento;

import io.github.alfregood20.apigestorfamiliarmedico.medicamento.enums.FormaFarmaceuticaEnum;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.enums.ViaAdministracionEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "medicamentos")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medicamento")
    private Long id;

    @Column(name = "nombre_comercial", nullable = false, length = 255)
    private String nombreComercial;

    @Column(name = "sustancia_activa", nullable = false)
    private String sustanciaActiva;

    @Column(nullable = false)
    private String concentracion;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_farmaceutica",nullable = false)
    private FormaFarmaceuticaEnum formaFarmaceutica;

    @Enumerated(EnumType.STRING)
    @Column(name = "via_administracion",nullable = false)
    private ViaAdministracionEnum viaAdministracion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "requiere_receta", nullable = false)
    private boolean requiereReceta = false;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "requiere_refrigeracion", nullable = false)
    private boolean requiereRefrigeracion = false;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "contraindicado_embarazo", nullable = false)
    private boolean contraindicadoEmbarazo = false;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "contraindicado_lactancia", nullable = false)
    private boolean contraindicadoLactancia = false;
}