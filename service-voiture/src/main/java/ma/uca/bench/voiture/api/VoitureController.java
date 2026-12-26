package ma.uca.bench.voiture.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API minimale du Service Voiture (etape A1).
 *
 * Le delai artificiel (parametre "delay") rend les differences entre
 * RestTemplate / Feign / WebClient observables : sans lui, la latence
 * locale serait dominee par le reseau loopback.
 */
@RestController
@RequestMapping("/api/cars")
public class VoitureController {

    @Value("${serveur.delay-ms:20}")
    private long delayMs;

    @GetMapping("/byClient/{clientId}")
    public List<Map<String, Object>> byClient(@PathVariable long clientId,
                                              @RequestParam(name = "delay", required = false) Long delay) {
        appliquerDelai(delay == null ? delayMs : delay);
        return List.of(voiture(10L, "Toyota", "Yaris", clientId),
                voiture(11L, "Dacia", "Logan", clientId));
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("delayMs", delayMs);
        m.put("instance", System.getenv().getOrDefault("HOSTNAME", "local"));
        return m;
    }

    private void appliquerDelai(long ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Map<String, Object> voiture(long id, String marque, String modele, long clientId) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("id", id);
        v.put("marque", marque);
        v.put("modele", modele);
        v.put("clientId", clientId);
        return v;
    }
}
