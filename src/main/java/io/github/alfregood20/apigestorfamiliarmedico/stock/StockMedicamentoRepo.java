package io.github.alfregood20.apigestorfamiliarmedico.stock;

import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.Medicamento;
import io.github.alfregood20.apigestorfamiliarmedico.stock.dto.StockResumenProyeccion;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.EstadoStockEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StockMedicamentoRepo extends JpaRepository<StockMedicamento, Long> {

    Optional<StockMedicamento> findByIdAndFamilia(Long id, Familia familia);

    boolean existsByFamiliaAndMedicamento_Id(Familia familia, Long medicamentoId);

    @Modifying
    @Query("""
            DELETE FROM StockMedicamento s
            WHERE s.familia = :familia
              AND s.medicamento.id = :medicamentoId
            """)
    void deleteByFamiliaAndMedicamento_Id(
            @Param("familia") Familia familia,
            @Param("medicamentoId") Long medicamentoId
    );

    @Query(
            value = """
                SELECT new io.github.alfregood20.apigestorfamiliarmedico.stock.dto.StockResumenProyeccion(
                    m.id,
                    m.nombreComercial,
                    m.sustanciaActiva,
                    m.concentracion,
                    m.formaFarmaceutica,
                    m.viaAdministracion,
                    m.requiereReceta,
                    m.requiereRefrigeracion,
                    m.contraindicadoEmbarazo,
                    m.contraindicadoLactancia,
                    SUM(s.cantidad),
                    SUM(s.cantidadMinima),
                    COUNT(s.id),
                    MIN(CASE
                        WHEN s.cantidad > 0
                          AND s.fechaCaducidad >= CURRENT_DATE
                          AND s.estado <> EstadoStockEnum.DESECHADO
                        THEN s.fechaCaducidad
                        ELSE NULL
                    END)
                )
                FROM StockMedicamento s
                JOIN s.medicamento m
                WHERE s.familia = :familia
                  AND (
                    LOWER(m.nombreComercial) LIKE LOWER(CONCAT(:nombre, '%')) OR
                    LOWER(m.sustanciaActiva) LIKE LOWER(CONCAT(:nombre, '%'))
                  )
                  AND (
                    (:estado IS NULL AND s.estado <> EstadoStockEnum.DESECHADO) OR
                    (:estado IS NOT NULL AND s.estado = :estado)
                  )
                GROUP BY m.id, m.nombreComercial, m.sustanciaActiva, m.concentracion,
                         m.formaFarmaceutica, m.viaAdministracion, m.requiereReceta,
                         m.requiereRefrigeracion, m.contraindicadoEmbarazo, m.contraindicadoLactancia
                HAVING (:bajoMinimo = false OR SUM(s.cantidad) <= SUM(s.cantidadMinima))
                ORDER BY m.nombreComercial ASC
                """,
            countQuery = """
                SELECT COUNT(DISTINCT m.id)
                FROM StockMedicamento s
                JOIN s.medicamento m
                WHERE s.familia = :familia
                  AND (
                    LOWER(m.nombreComercial) LIKE LOWER(CONCAT(:nombre, '%')) OR
                    LOWER(m.sustanciaActiva) LIKE LOWER(CONCAT(:nombre, '%'))
                  )
                  AND (
                    (:estado IS NULL AND s.estado <> EstadoStockEnum.DESECHADO) OR
                    (:estado IS NOT NULL AND s.estado = :estado)
                  )
                  AND (
                    :bajoMinimo = false OR m.id IN (
                        SELECT m2.id
                        FROM StockMedicamento s2
                        JOIN s2.medicamento m2
                        WHERE s2.familia = :familia
                          AND (
                            LOWER(m2.nombreComercial) LIKE LOWER(CONCAT(:nombre, '%')) OR
                            LOWER(m2.sustanciaActiva) LIKE LOWER(CONCAT(:nombre, '%'))
                          )
                          AND (
                            (:estado IS NULL AND s2.estado <> EstadoStockEnum.DESECHADO) OR
                            (:estado IS NOT NULL AND s2.estado = :estado)
                          )
                        GROUP BY m2.id
                        HAVING SUM(s2.cantidad) <= SUM(s2.cantidadMinima)
                    )
                  )
                """
    )
    Page<StockResumenProyeccion> obtenerResumenPorFiltros(
            @Param("familia") Familia familia,
            @Param("nombre") String nombre,
            @Param("bajoMinimo") boolean bajoMinimo,
            @Param("estado") EstadoStockEnum estado,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "medicamento")
    List<StockMedicamento> findByFamiliaAndMedicamento_IdOrderByFechaCaducidadAscIdAsc(
            Familia familia,
            Long medicamentoId
    );

    boolean existsByMedicamentoAndFamiliaAndLoteIgnoreCase(
            Medicamento medicamento,
            Familia familia,
            String lote
    );

    boolean existsByMedicamentoAndFamiliaAndLoteIgnoreCaseAndIdNot(
            Medicamento medicamento,
            Familia familia,
            String lote,
            Long id
    );

    // PARA EL DASHBOARD
    int countByFamilia(Familia familia);
    int countByFamiliaAndEstadoAndFechaCaducidadBetween(Familia familia, EstadoStockEnum estado, LocalDate inicio, LocalDate fin);
}