package ma.uca.bench.client.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.uca.bench.client.domain.Voiture;
import ma.uca.bench.client.service.CarLookupService;

/**
 * Les 3 endpoints de validation de l'enonce (etape A2).
 * Chacun renvoie le meme JSON, plus la duree de l'appel distant.
 */
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final CarLookupService carLookupService;

    public ClientController(CarLookupService carLookupService) {
        this.carLookupService = carLookupService;
    }

    @GetMapping("/{id}/car/rest")
    public Map<String, Object> viaRest(@PathVariable long id) {
        long t0 = System.nanoTime();
        List<Voiture> voitures = carLookupService.viaRestTemplate(id);
        return reponse("RestTemplate", id, voitures, t0);
    }

    @GetMapping("/{id}/car/feign")
    public Map<String, Object> viaFeign(@PathVariable long id) {
        long t0 = System.nanoTime();
        List<Voiture> voitures = carLookupService.viaFeign(id);
        return reponse("Feign", id, voitures, t0);
    }

    @GetMapping("/{id}/car/webclient")
    public Map<String, Object> viaWebClient(@PathVariable long id) {
        long t0 = System.nanoTime();
        List<Voiture> voitures = carLookupService.viaWebClient(id);
        return reponse("WebClient", id, voitures, t0);
    }

    private Map<String, Object> reponse(String technique, long id, List<Voiture> voitures, long t0) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("technique", technique);
        m.put("clientId", id);
        m.put("appelMs", (System.nanoTime() - t0) / 1_000_000.0);
        m.put("voitures", voitures);
        return m;
    }
}
