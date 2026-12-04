package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.medicamento.dto.MedicamentoResponse;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;

import java.math.BigDecimal;
import java.util.List;

public record StockDetalleResponse(
        MedicamentoResponse medicamento,
        BigDecimal cantidadTotal,
        BigDecimal cantidadMinimaTotal,
        UnidadStockEnum unidad,
        int totalLotes,
        boolean stockBajo,
        List<LoteStockDto> lotes
) {
}
