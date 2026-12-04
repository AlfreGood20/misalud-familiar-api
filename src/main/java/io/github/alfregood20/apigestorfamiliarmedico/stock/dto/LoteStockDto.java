package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.EstadoStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.PresentacionStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoteStockDto(
        Long idStock,
        String lote,
        PresentacionStockEnum presentacion,
        BigDecimal contenidoPorEmpaque,
        BigDecimal cantidad,
        BigDecimal cantidadMinima,
        UnidadStockEnum unidad,
        String ubicacion,
        boolean abierto,
        EstadoStockEnum estado,
        LocalDate fechaCaducidad,
        long diasParaCaducar,
        LocalDateTime fechaRegistro
) {
}
