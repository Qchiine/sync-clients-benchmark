package ma.uca.bench.client.service;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import ma.uca.bench.client.domain.Voiture;
import ma.uca.bench.client.feign.VoitureFeignClient;

/**
 * Les 3 techniques d'appel, cote a cote.
 *
 * URL logique identique (http://SERVICE-VOITURE/api/cars/byClient/{id}) :
 * seule la maniere de l'executer change, ce qui rend la comparaison honnete.
 * Le compteur de temps mesure uniquement l'appel distant (pas la serialisation
 * de la reponse du Service Client).
 */
@Service
public class CarLookupService {

    private static final String BASE_URL = "http://SERVICE-VOITURE/api/cars/byClient/";
    private static final ParameterizedTypeReference<List<Voiture>> TYPE_LISTE =
            new ParameterizedTypeReference<>() { };

    private final RestTemplate restTemplate;
    private final VoitureFeignClient feignClient;
    private final WebClient.Builder webClientBuilder;

    public CarLookupService(RestTemplate restTemplate,
                            VoitureFeignClient feignClient,
                            WebClient.Builder webClientBuilder) {
        this.restTemplate = restTemplate;
        this.feignClient = feignClient;
        this.webClientBuilder = webClientBuilder;
    }

    public List<Voiture> viaRestTemplate(long clientId) {
        ResponseEntity<List<Voiture>> reponse = restTemplate.exchange(
                BASE_URL + clientId, HttpMethod.GET, null, TYPE_LISTE);
        return reponse.getBody() == null ? List.of() : reponse.getBody();
    }

    public List<Voiture> viaFeign(long clientId) {
        return feignClient.voituresDuClient(clientId);
    }

    public List<Voiture> viaWebClient(long clientId) {
        return webClientBuilder.build()
                .get()
                .uri(BASE_URL + clientId)
                .retrieve()
                .bodyToMono(TYPE_LISTE)
                .block();
    }
}
