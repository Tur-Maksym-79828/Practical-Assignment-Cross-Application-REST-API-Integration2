package com.mtrxxp.officecorner;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param productsUrl full URL of the partner's product list; blank when not configured yet
 */
@ConfigurationProperties("partner")
public record PartnerProperties(String name, String productsUrl, Duration connectTimeout, Duration readTimeout) {
}
