package com.mtrxxp.officecorner;

import java.net.http.HttpClient;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the partner's REST API. A failure becomes a result, never an exception. */
@Component
public class PartnerClient {

    private static final Logger log = LoggerFactory.getLogger(PartnerClient.class);

    private final PartnerProperties partner;
    private final RestClient client;

    public PartnerClient(PartnerProperties partner) {
        this.partner = partner;
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(partner.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(partner.readTimeout());
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    public ExternalProducts fetchProducts() {
        if (partner.productsUrl() == null || partner.productsUrl().isBlank()) {
            return unavailable("The supplier API address is not configured.");
        }
        try {
            List<ExternalProduct> products = client.get()
                    .uri(partner.productsUrl())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() { });
            if (products == null) {
                return unavailable("The supplier API returned an empty response.");
            }
            return new ExternalProducts(partner.name(), true, null,
                    products.stream().filter(Objects::nonNull).toList());
        } catch (RuntimeException e) {
            // Timeouts, refused connections, HTTP errors and invalid JSON all end up here.
            log.warn("Partner API call failed: {}", e.toString());
            return unavailable("The supplier API is temporarily unavailable.");
        }
    }

    private ExternalProducts unavailable(String message) {
        return new ExternalProducts(partner.name(), false, message, List.of());
    }
}
