package ma.uca.bench.client.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

/** Technique 3 : WebClient avec un pool de connexions borne. */
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        ConnectionProvider pool = ConnectionProvider.builder("client-pool")
                .maxConnections(400)
                .pendingAcquireMaxCount(1000)
                .build();
        HttpClient http = HttpClient.create(pool);
        return WebClient.builder().clientConnector(new ReactorClientHttpConnector(http));
    }
}
