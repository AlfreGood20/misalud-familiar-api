package io.github.alfregood20.apigestorfamiliarmedico.familia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FamiliaRepo extends JpaRepository<Familia, Long> {
}
