package io.github.alfregood20.apigestorfamiliarmedico.integrante;

import io.github.alfregood20.apigestorfamiliarmedico.alergia.dto.IntegranteAlergiaRequest;
import io.github.alfregood20.apigestorfamiliarmedico.configuration.CustomUserDetails;
import io.github.alfregood20.apigestorfamiliarmedico.consultas.dto.ConsultaResponse;
import io.github.alfregood20.apigestorfamiliarmedico.estudio.dto.EstudioLaboratorioResponse;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.dto.CartillaVacunacionResponse;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.dto.IntegranteDetalleResponse;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.dto.IntegranteRequest;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.dto.IntegranteResponse;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.ActualizarIntegrantePadecimientoRequest;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.IntegrantePadecimientoRequest;
import io.github.alfregood20.apigestorfamiliarmedico.receta.dto.RecetaResponse;
import io.github.alfregood20.apigestorfamiliarmedico.vacunas.enums.EstadoVacunaEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/integrantes")
@RequiredArgsConstructor
@Tag(name = "Gestion de integrantes", description = "Endpoints para gestion de los integrantes del usuario aqui podras hacer diferentes operaciones.")
public class IntegranteControl {

    private final IntegranteServc integranteServc;

    @Operation(
            summary = "Crea nuevo integrante de la familia",
            description = "**ROLES:** ADMIN"
    )
    @PostMapping
    public ResponseEntity<IntegranteResponse> crear(
            @Valid @RequestBody IntegranteRequest request
    ){
        return new ResponseEntity<IntegranteResponse>(integranteServc.crear(request), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Obtener todo los integrantes de la familia",
            description = "**ROLES:** ADMIN y CUIDADOR"
    )
    @GetMapping
    public ResponseEntity<List<IntegranteResponse>> obtenerListado(){
        return ResponseEntity.ok(integranteServc.obtenerListado());
    }

    @Operation(
            summary = "Eliminar integrante de la familia",
            description = "**ROLE:** ADMIN"
    )
    @DeleteMapping("/{idIntegrante}")
    public ResponseEntity<Void> eliminar(@PathVariable Long idIntegrante){
        integranteServc.eliminar(idIntegrante);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Añadir alergia a un integrante de la familia",
            description = "**ROLE:** ADMIN"
    )
    @PostMapping("/{idIntegrante}/alergias")
    public ResponseEntity<IntegranteDetalleResponse> asignarAlergia(
            @PathVariable Long idIntegrante,
            @RequestBody @Valid IntegranteAlergiaRequest request
    ){
        return new ResponseEntity<IntegranteDetalleResponse>(integranteServc.asignarleAlergia(idIntegrante, request), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Quitar alergia de un integrante de la familia",
            description = "**ROLE:** ADMIN"
    )
    @DeleteMapping("/{idIntegrante}/alergias/{idAlergia}")
    public ResponseEntity<IntegranteDetalleResponse> quitarAlergia(
            @PathVariable Long idIntegrante,
            @PathVariable Long idAlergia
    ) {
        return ResponseEntity.ok(integranteServc.quitarAlergia(idIntegrante, idAlergia));
    }

    @Operation(
            summary = "Añadir padecimiento a un integrante de la familia",
            description = "**ROLE:** ADMIN"
    )
    @PostMapping("/{idIntegrante}/padecimientos")
    public ResponseEntity<IntegranteDetalleResponse> asignarPadecimiento(
            @PathVariable Long idIntegrante,
            @RequestBody @Valid IntegrantePadecimientoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(integranteServc.asignarlePadecimiento(idIntegrante, request));
    }

    @Operation(
            summary = "Quitar padecimiento de un integrante de la familia",
            description = "**ROLE:** ADMIN"
    )
    @DeleteMapping("/{idIntegrante}/padecimientos/{idPadecimiento}")
    public ResponseEntity<IntegranteDetalleResponse> quitarPadecimiento(
            @PathVariable Long idIntegrante,
            @PathVariable Long idPadecimiento
    ) {
        return ResponseEntity.ok(integranteServc.quitarPadecimiento(idIntegrante, idPadecimiento));
    }

    @Operation(
            summary = "Actualizar datos de un padecimiento de un integrante",
            description = "Actualiza únicamente los campos enviados. **ROLE:** ADMIN"
    )
    @PatchMapping("/{idIntegrante}/padecimientos/{idPadecimiento}")
    public ResponseEntity<IntegranteDetalleResponse> actualizarPadecimiento(
            @PathVariable Long idIntegrante,
            @PathVariable Long idPadecimiento,
            @RequestBody @Valid ActualizarIntegrantePadecimientoRequest request
    ) {
        return ResponseEntity.ok(integranteServc.actualizarPadecimiento(idIntegrante, idPadecimiento, request));
    }

    @Operation(
            summary = "Obtener detalle de un integrante de la familia",
            description = "**ROLES:** ADMIN y CUIDADOR"
    )
    @GetMapping("/{idIntegrante}")
    public ResponseEntity<IntegranteDetalleResponse> obtenerDetalle(@PathVariable Long idIntegrante){
        return ResponseEntity.ok(integranteServc.obtenerDetalle(idIntegrante));
    }

    @Operation(
            summary = "Actualizar los datos de un integrante de la familia",
            description = "**ROLES:** ADMIN"
    )
    @PutMapping("/{idIntegrante}")
    public ResponseEntity<IntegranteDetalleResponse> actualizarDatos(
            @PathVariable Long idIntegrante,
            @RequestBody @Valid IntegranteRequest request
    ){
        return ResponseEntity.ok(integranteServc.actualizarDatos(idIntegrante, request));
    }

    @Operation(
            summary = "Obtener las consultas medicas de un integrante de la familia",
            description = "**ROLES:** ADMIN"
    )
    @GetMapping("/{idIntegrante}/consultas")
    public ResponseEntity<Page<ConsultaResponse>> obtenerConsultas(
            @PathVariable Long idIntegrante,
            @ParameterObject @PageableDefault(size = 5, sort = "fechaConsulta", direction = Sort.Direction.ASC) Pageable pageable
    ){
        return ResponseEntity.ok(integranteServc.obtenerConsultas(idIntegrante, pageable));
    }

    @Operation(
            summary = "Obtener los estudios de laboratorio de un integrante",
            description = "**ROLES:** ADMIN y CUIDADOR"
    )
    @GetMapping("/{idIntegrante}/estudios")
    public ResponseEntity<Page<EstudioLaboratorioResponse>> obtenerEstudios(
            @PathVariable Long idIntegrante,
            @ParameterObject @PageableDefault(size = 5, sort = "fechaEstudio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(integranteServc.obtenerEstudios(idIntegrante, pageable));
    }

    @Operation(
            summary = "Obtener las recetas médicas de un integrante",
            description = "**ROLES:** ADMIN y CUIDADOR"
    )
    @GetMapping("/{idIntegrante}/recetas")
    public ResponseEntity<Page<RecetaResponse>> obtenerRecetas(
            @PathVariable Long idIntegrante,
            @ParameterObject @PageableDefault(size = 5, sort = "fechaEmision", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(integranteServc.obtenerRecetas(idIntegrante, pageable));
    }

    @Operation(
            summary = "Obtener cartilla de vacunación de un integrante",
            description = "Genera y devuelve de forma paginada la cartilla de vacunación del integrante agrupada por vacuna, " +
                    "calculando automáticamente el estado de cada dosis (APLICADA, PENDIENTE, ATRASADA, FUTURA) " +
                    "según su edad en meses y el esquema oficial."
    )
    @GetMapping("/{idIntegrante}/cartilla-vacunacion")
    public ResponseEntity<Page<CartillaVacunacionResponse>> obtenerCartillaVacunacion(
            @PathVariable Long idIntegrante,
            @Parameter(description = "Filtrar vacunas por coincidencia parcial en su nombre")
            @RequestParam(required = false, defaultValue = "") String nombreVacuna,
            @Parameter(description = "Filtrar vacunas que tengan al menos una dosis en el estado indicado (APLICADA, PENDIENTE, ATRASADA, FUTURA)")
            @RequestParam(required = false) EstadoVacunaEnum estado,
            @ParameterObject @PageableDefault(size = 5) Pageable pageable
    ){
        return ResponseEntity.ok(integranteServc.obtenerCartillaVacunacion(nombreVacuna, estado, idIntegrante, pageable));
    }

}