package io.github.alfregood20.apigestorfamiliarmedico.integrante;

import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IntegranteRepo extends JpaRepository<Integrante, Long> {

    List<Integrante> findByFamilia (Familia familia);
    Optional<Integrante> findByIdAndFamilia(Long idIntegrate, Familia familia);

    int countByFamilia(Familia familia);
}