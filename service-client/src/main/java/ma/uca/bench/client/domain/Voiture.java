package ma.uca.bench.client.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Representation locale de la voiture (le payload renvoye par SERVICE-VOITURE). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Voiture {
    private Long id;
    private String marque;
    private String modele;
    private Long clientId;
}
