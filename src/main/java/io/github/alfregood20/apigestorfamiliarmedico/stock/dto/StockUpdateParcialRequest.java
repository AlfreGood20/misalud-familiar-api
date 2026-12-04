package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.EstadoStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.PresentacionStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StockUpdateParcialRequest(
        @PositiveOrZero(message = "El valor tiene que ser positivo")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal cantidad,
        @Positive(message = "El contenido debe ser positivo")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal contenidoPorEmpaque,
        @PositiveOrZero(message = "El valor tiene que ser positivo")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal cantidadMinima,
        EstadoStockEnum estado,
        UnidadStockEnum unidad,
        PresentacionStockEnum presentacion,
        @NotBlank(message = "El lote no puede estar vacío")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String lote,
        @Size(max = 150, message = "Máximo 150 caracteres")
        String ubicacion,
        Boolean abierto
) {
}
