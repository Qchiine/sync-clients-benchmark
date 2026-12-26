package ma.uca.bench.client.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import ma.uca.bench.client.domain.Voiture;

/** Technique 2 : client declaratif Feign sur le nom logique. */
@FeignClient(name = "SERVICE-VOITURE")
public interface VoitureFeignClient {

    @GetMapping("/api/cars/byClient/{clientId}")
    List<Voiture> voituresDuClient(@PathVariable("clientId") long clientId);
}
