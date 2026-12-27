package com.mtrxxp.officecorner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ProductControllerTests {

    private static final String MOUSE =
            "{\"name\":\"Mouse\",\"description\":\"Wireless\",\"price\":99.5,\"currency\":\"PLN\",\"quantity\":3}";

    @Autowired
    WebApplicationContext context;

    @Autowired
    ProductRepository repository;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void crudLifecycle() throws Exception {
        String body = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(MOUSE))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(body, "$.id");

        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Mouse"))
                .andExpect(jsonPath("$[0].price").value(99.5));

        mvc.perform(put("/api/products/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(MOUSE.replace("Mouse", "Trackball")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trackball"));

        mvc.perform(delete("/api/products/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidProductIsRejected() throws Exception {
        for (String invalid : new String[] {
                MOUSE.replace("Mouse", " "), MOUSE.replace("99.5", "-1"), MOUSE.replace("99.5", "1.999"),
                MOUSE.replace("PLN", "zloty"), MOUSE.replace(",\"quantity\":3", ""), "not json"}) {
            mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(invalid))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void unavailableSupplierDoesNotBreakTheApi() throws Exception {
        mvc.perform(get("/api/external-products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.products.length()").value(0));
        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }
}
