package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.exception.DuplicateException;
import io.github.alfregood20.apigestorfamiliarmedico.exception.RecursoNoEncontradoException;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.PadecimientoRequest;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.dto.PadecimientoResponse;
import io.github.alfregood20.apigestorfamiliarmedico.padecimiento.enums.TipoPadecimientoEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PadecimientoServ {

    private final PadecimientoRepo padecimientoRepo;

    @Transactional
    public PadecimientoResponse crear(PadecimientoRequest request) {
        String nombre = request.nombre().trim();
        if (padecimientoRepo.existsByNombreIgnoreCase(nombre)) {
            throw new DuplicateException("El padecimiento " + nombre + " ya está registrado");
        }

        Padecimiento padecimiento = Padecimiento.builder()
                .nombre(nombre)
                .tipo(request.tipo() != null ? request.tipo() : TipoPadecimientoEnum.CRONICO)
                .descripcion(request.descripcion())
                .build();

        return toResponse(padecimientoRepo.save(padecimiento));
    }

    @Transactional
    public void desactivar(Long id) {
        Padecimiento padecimiento = padecimientoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Padecimiento con ID: " + id + " no encontrado"));
        padecimiento.setActivo(false);
    }

    @Transactional(readOnly = true)
    public List<PadecimientoResponse> obtenerPorFiltro(String nombre, TipoPadecimientoEnum tipo, Boolean activo) {
        return padecimientoRepo.buscarPorFiltro(nombre.trim(), tipo, activo)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PadecimientoResponse toResponse(Padecimiento padecimiento) {
        return new PadecimientoResponse(
                padecimiento.getId(),
                padecimiento.getNombre(),
                padecimiento.getTipo(),
                padecimiento.getDescripcion(),
                padecimiento.isActivo()
        );
    }
}
