package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.medicamento.enums.FormaFarmaceuticaEnum;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.enums.ViaAdministracionEnum;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockResumenProyeccion(
        Long idMedicamento,
        String nombreComercial,
        String sustanciaActiva,
        String concentracion,
        FormaFarmaceuticaEnum formaFarmaceutica,
        ViaAdministracionEnum viaAdministracion,
        boolean requiereReceta,
        boolean requiereRefrigeracion,
        boolean contraindicadoEmbarazo,
        boolean contraindicadoLactancia,
        BigDecimal cantidadTotal,
        BigDecimal cantidadMinimaTotal,
        Long totalLotes,
        LocalDate proximaCaducidad
) {
}
