package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.model.Konstanta;
import hr.krvnaveza.repository.KonstantaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class KonstantaService {
    private final KonstantaRepository konstantaRepository;

    public KonstantaService(KonstantaRepository konstantaRepository) {
        this.konstantaRepository = konstantaRepository;
    }

    public int dohvatiInt(String key){
        Konstanta konstanta = konstantaRepository.findById(key).orElseThrow(() ->
                new IllegalStateException("Nedostaje konstanta: "+key));
        try {
            int val = Integer.parseInt(konstanta.getVal());
            if (val<=0){
                throw new IllegalStateException("Konstanta mora biti pozitivna: " + key);
            }
            return val;
        } catch (NumberFormatException e){
            throw new IllegalStateException("Neispravna vrijednost konstante: " + key);
        }
    }
}
