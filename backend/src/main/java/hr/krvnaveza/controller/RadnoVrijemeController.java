package hr.krvnaveza.controller;

import hr.krvnaveza.domain.dto.RadnoVrijemeDto;
import hr.krvnaveza.repository.RadnoVrijemeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/centri")
public class RadnoVrijemeController {

    private final RadnoVrijemeRepository repository;


    public RadnoVrijemeController(RadnoVrijemeRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{id}/radno-vrijeme")
    public List<RadnoVrijemeDto> radnoVrijeme(@PathVariable int id) {
        return repository.findByCenterIdOrderByDan(id).stream()
                .map(r -> new RadnoVrijemeDto(r.getDan(), r.getPocetak(), r.getKraj()))
                .toList();
    }
}
