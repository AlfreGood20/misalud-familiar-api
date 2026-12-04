package io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PadecimientoRequest(
        @NotBlank(message = "Es obligatorio")
        @Size(max = 200, message = "Máximo 200 caracteres")
        String nombre,
        TipoPadecimientoEnum tipo,
        String descripcion
) {
}
