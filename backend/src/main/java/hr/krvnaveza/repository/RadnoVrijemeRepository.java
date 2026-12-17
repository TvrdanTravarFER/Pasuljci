package hr.krvnaveza.repository;

import hr.krvnaveza.domain.model.RadnoVrijeme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RadnoVrijemeRepository extends JpaRepository<RadnoVrijeme, RadnoVrijeme.Kljuc> {

    List<RadnoVrijeme> findByCenterIdOrderByDan(int centerId);
}
