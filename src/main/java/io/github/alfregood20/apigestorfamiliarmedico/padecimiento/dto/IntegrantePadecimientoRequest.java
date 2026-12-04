package io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.EstadoPadecimientoEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record IntegrantePadecimientoRequest(
        @NotNull(message = "Es obligatorio")
        @Positive(message = "El valor tiene que ser positivo")
        Long idPadecimiento,
        @PastOrPresent(message = "La fecha de diagnóstico no puede ser futura")
        LocalDate fechaDiagnostico,
        EstadoPadecimientoEnum estado,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String observaciones
) {
}
