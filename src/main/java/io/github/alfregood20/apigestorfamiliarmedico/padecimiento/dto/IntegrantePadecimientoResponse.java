package io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.EstadoPadecimientoEnum;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record IntegrantePadecimientoResponse(
        Long idPadecimiento,
        String nombre,
        TipoPadecimientoEnum tipo,
        LocalDate fechaDiagnostico,
        EstadoPadecimientoEnum estado,
        String observaciones,
        LocalDateTime fechaRegistro
) {
}
