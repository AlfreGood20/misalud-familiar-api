package io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.EstadoPadecimientoEnum;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ActualizarIntegrantePadecimientoRequest(
        @PastOrPresent(message = "La fecha de diagnóstico no puede ser futura")
        LocalDate fechaDiagnostico,
        EstadoPadecimientoEnum estado,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String observaciones
) {
    public boolean contieneCambios() {
        return fechaDiagnostico != null || estado != null || observaciones != null;
    }
}
