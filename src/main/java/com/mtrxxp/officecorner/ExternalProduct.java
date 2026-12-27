package com.mtrxxp.officecorner;

import java.math.BigDecimal;

/** A product as described by the shared API contract. Unknown JSON fields are ignored. */
public record ExternalProduct(Long id, String name, String description, BigDecimal price,
                              String currency, Integer quantity) {
}
