package ma.uca.bench.client.config;

import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.TimeValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Un seul pool Apache HttpClient 5, partage par RestTemplate et Feign.
 * Deux beans distincts provoquaient une ambiguite d'injection.
 */
@Configuration
public class HttpPoolConfig {

    @Bean(destroyMethod = "close")
    public PoolingHttpClientConnectionManager httpPool() {
        PoolingHttpClientConnectionManager pool = new PoolingHttpClientConnectionManager();
        pool.setMaxTotal(400);
        pool.setDefaultMaxPerRoute(400);
        pool.setValidateAfterInactivity(TimeValue.ofSeconds(2));
        return pool;
    }
}
