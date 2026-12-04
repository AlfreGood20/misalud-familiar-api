package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.PadecimientoRequest;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.PadecimientoResponse;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/padecimientos")
@RequiredArgsConstructor
@Tag(name = "Catálogo de padecimientos", description = "Gestión del catálogo global de padecimientos")
public class PadecimientoControl {

    private final PadecimientoServ padecimientoServ;

    @Operation(summary = "Crear un padecimiento")
    @PostMapping
    public ResponseEntity<PadecimientoResponse> crear(@Valid @RequestBody PadecimientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(padecimientoServ.crear(request));
    }

    @Operation(summary = "Desactivar un padecimiento")
    @DeleteMapping("/{idPadecimiento}")
    public ResponseEntity<Void> desactivar(@PathVariable Long idPadecimiento) {
        padecimientoServ.desactivar(idPadecimiento);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Consultar padecimientos")
    @GetMapping
    public ResponseEntity<List<PadecimientoResponse>> listado(
            @Parameter(description = "Texto inicial del nombre")
            @RequestParam(required = false, defaultValue = "") String nombre,
            @RequestParam(required = false) TipoPadecimientoEnum tipo,
            @RequestParam(required = false, defaultValue = "true") Boolean activo
    ) {
        return ResponseEntity.ok(padecimientoServ.obtenerPorFiltro(nombre, tipo, activo));
    }
}
