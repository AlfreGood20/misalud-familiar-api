package io.github.alfregood20.apigestorfamiliarmedico.alerta;

import io.github.alfregood20.apigestorfamiliarmedico.alerta.dto.AlertaResponse;
import io.github.alfregood20.apigestorfamiliarmedico.alerta.enums.TipoAlertaEnum;
import io.github.alfregood20.apigestorfamiliarmedico.configuration.SecurityFacade;
import io.github.alfregood20.apigestorfamiliarmedico.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertaServ {

    private final AlertaRepo alertaRepo;
    private final SecurityFacade securityFacade;

    @Transactional(readOnly = true)
    public Page<AlertaResponse> obtenerPorFiltros(
            Long idIntegrante,
            TipoAlertaEnum tipo,
            boolean soloNoLeidas,
            Pageable pageable
    ) {
        return alertaRepo
                .buscarPorFiltro(securityFacade.getFamilia(), idIntegrante, tipo, soloNoLeidas, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public long contarNoLeidas() {
        return alertaRepo.countByFamiliaAndLeidaFalse(securityFacade.getFamilia());
    }

    @Transactional
    public AlertaResponse marcarComoLeida(Long idAlerta) {
        Alerta alerta = alertaRepo.findByIdAndFamilia(idAlerta, securityFacade.getFamilia())
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta con ID: "+idAlerta+" no encontrada"));

        if (!alerta.isLeida()) {
            alerta.setLeida(true);
            alerta = alertaRepo.save(alerta);
        }

        return toResponse(alerta);
    }

    @Transactional
    public int marcarTodasComoLeidas() {
        return alertaRepo.marcarTodasComoLeidas(securityFacade.getFamilia());
    }

    @Transactional
    public void eliminar(Long idAlerta) {
        Alerta alerta = alertaRepo.findByIdAndFamilia(idAlerta, securityFacade.getFamilia())
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta con ID: " +idAlerta+" no encontrada"));

        alertaRepo.delete(alerta);
    }


    // ======= FUNCIONES REUTILIZABLES ========
    private AlertaResponse toResponse(Alerta alerta) {
        Long idIntegrante = null;
        String nombreIntegrante = null;

        if (alerta.getIntegrante() != null) {
            idIntegrante = alerta.getIntegrante().getId();
            nombreIntegrante = (alerta.getIntegrante().getNombre() + " "
                    + alerta.getIntegrante().getApellidoPaterno()
                    + (alerta.getIntegrante().getApellidoMaterno() != null
                    ? " " + alerta.getIntegrante().getApellidoMaterno()
                    : "")).trim();
        }

        return new AlertaResponse(
                alerta.getId(),
                idIntegrante,
                nombreIntegrante,
                alerta.getReferencia(),
                alerta.getTipo(),
                alerta.getMensaje(),
                alerta.isLeida(),
                alerta.getFechaGeneracion()
        );
    }
}
