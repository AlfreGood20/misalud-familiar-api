package io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;

public record PadecimientoResponse(
        Long id,
        String nombre,
        TipoPadecimientoEnum tipo,
        String descripcion,
        boolean activo
) {
}
