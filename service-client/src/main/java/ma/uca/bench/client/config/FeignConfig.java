package ma.uca.bench.client.config;

import org.springframework.context.annotation.Configuration;

/**
 * Feign : aucune configuration de client ici.
 *
 * - le pool vient de HttpPoolConfig (bean unique),
 * - le load-balancing est assure par Spring Cloud si l'on ne declare
 *   PAS de bean feign.Client (sinon "Hote inconnu SERVICE-VOITURE"),
 * - HC5 est active par propriete : spring.cloud.openfeign.httpclient.hc5.enabled.
 */
@Configuration
public class FeignConfig {
}
