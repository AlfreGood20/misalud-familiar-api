package io.github.alfregood20.apigestorfamiliarmedico.stock;

import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.Medicamento;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.EstadoStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.PresentacionStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "stock_medicamentos",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_stock_familia_medicamento_lote",
                columnNames = {"id_familia", "id_medicamento", "lote"}
        )
)
public class StockMedicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_familia", nullable = false)
    private Familia familia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medicamento", nullable = false)
    private Medicamento medicamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Builder.Default
    @ColumnDefault("1.00")
    @Column(name = "contenido_por_empaque", nullable = false, precision = 10, scale = 2)
    private BigDecimal contenidoPorEmpaque = BigDecimal.ONE;

    @Builder.Default
    @ColumnDefault("0.00")
    @Column(name = "cantidad_minima", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadMinima = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private UnidadStockEnum unidad;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'OTRO'")
    @Column(name = "presentacion", length = 20, nullable = false)
    private PresentacionStockEnum presentacion = PresentacionStockEnum.OTRO;

    @Builder.Default
    @ColumnDefault("'SIN_LOTE'")
    @Column(name = "lote", length = 100, nullable = false)
    private String lote = "SIN_LOTE";

    @Column(length = 150)
    private String ubicacion;

    @Builder.Default
    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean abierto = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private EstadoStockEnum estado = EstadoStockEnum.DISPONIBLE;

    @Column(name = "fecha_caducidad", nullable = false)
    private LocalDate fechaCaducidad;

    @CreationTimestamp
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}