package io.github.alfregood20.apigestorfamiliarmedico.padecimiento;

import io.github.alfregood20.apigestorfamiliarmedico.integrante.Integrante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntegrantePadecimientoRepo extends JpaRepository<IntegrantePadecimiento, IntegrantePadecimientoId> {
    List<IntegrantePadecimiento> findByIntegrante(Integrante integrante);
}
