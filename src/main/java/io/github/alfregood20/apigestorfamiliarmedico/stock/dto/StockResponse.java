package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.medicamento.dto.MedicamentoResponse;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockResponse(
        MedicamentoResponse medicamento,
        BigDecimal cantidadTotal,
        BigDecimal cantidadMinimaTotal,
        UnidadStockEnum unidad,
        int totalLotes,
        boolean stockBajo,
        boolean tieneLotesProximosACaducar,
        LocalDate proximaCaducidad
) {
}
