package hr.krvnaveza.repository;

import hr.krvnaveza.domain.model.Darivatelj;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DarivateljRepository extends JpaRepository<Darivatelj, Long> {
}
