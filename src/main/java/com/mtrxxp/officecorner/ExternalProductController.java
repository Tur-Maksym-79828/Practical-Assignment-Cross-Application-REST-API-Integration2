package com.mtrxxp.officecorner;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Used by our web interface: the browser never calls the partner directly. */
@RestController
public class ExternalProductController {

    private final PartnerClient partner;

    public ExternalProductController(PartnerClient partner) {
        this.partner = partner;
    }

    @GetMapping("/api/external-products")
    public ExternalProducts list() {
        return partner.fetchProducts();
    }
}
