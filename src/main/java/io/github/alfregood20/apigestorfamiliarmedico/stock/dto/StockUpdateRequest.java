package io.github.alfregood20.apigestorfamiliarmedico.stock.dto;

import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.PresentacionStockEnum;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockUpdateRequest(
        @NotNull(message = "Es obligatorio")
        @PositiveOrZero(message = "Debe ser positivo o cero")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal cantidad,
        @Positive(message = "El contenido debe ser positivo")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal contenidoPorEmpaque,
        @NotNull(message = "Es obligatorio")
        @PositiveOrZero(message = "Debe ser positivo o cero")
        @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
        BigDecimal cantidadMinima,
        @NotNull(message = "Es obligatorio")
        UnidadStockEnum unidad,
        @NotNull(message = "Es obligatorio")
        LocalDate fechaCaducidad,
        @NotNull(message = "Es obligatorio")
        PresentacionStockEnum presentacion,
        @NotBlank(message = "Es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String lote,
        @Size(max = 150, message = "Máximo 150 caracteres")
        String ubicacion,
        boolean abierto
) {
}
