package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PadecimientoRepo extends JpaRepository<Padecimiento, Long> {

    @Query("""
           SELECT p FROM Padecimiento p
           WHERE LOWER(p.nombre) LIKE CONCAT(LOWER(:nombre), '%')
           AND (:tipo IS NULL OR p.tipo = :tipo)
           AND (:activo IS NULL OR p.activo = :activo)
           ORDER BY p.nombre ASC
           """)
    List<Padecimiento> buscarPorFiltro(
            @Param("nombre") String nombre,
            @Param("tipo") TipoPadecimientoEnum tipo,
            @Param("activo") Boolean activo
    );

    boolean existsByNombreIgnoreCase(String nombre);
}
