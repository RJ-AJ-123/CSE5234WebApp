package com.cse5234.inventorymanagement.controller;

import com.cse5234.inventorymanagement.service.InventoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InventoryControllerTest {
    private static final String INVENTORY = "/inventory-management/inventory";
    private EmbeddedDatabase db;
    private MockMvc mvc;

    /** In-memory H2 (MySQL mode) loaded with the same SQL scripts that set up RDS. */
    @BeforeEach
    void setUp() {
        db = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .generateUniqueName(true)
                .addScripts("db/schema.sql", "db/data.sql")
                .build();
        InventoryService service = new InventoryService(JdbcClient.create(db));
        mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();
    }

    @AfterEach
    void tearDown() {
        db.shutdown();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/items"})
    void returnsTheCatalogAsAnArrayWithTheExistingProductFields(String suffix) throws Exception {
        request(get(INVENTORY + suffix))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].length()").value(8))
                .andExpect(jsonPath("$[0].id").value("p1"))
                .andExpect(jsonPath("$[0].name").value("Wireless Mouse"))
                .andExpect(jsonPath("$[0].price").value(24.99))
                .andExpect(jsonPath("$[0].availableQuantity").value(50))
                .andExpect(jsonPath("$[0].imageUrl").value("placeholder1.png"))
                .andExpect(jsonPath("$[0].categoryId").value("input-devices"))
                .andExpect(jsonPath("$[0].category").value("Input Devices"))
                .andExpect(jsonPath("$[0].description").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"p2", "P2"})
    void idLookupReturnsOneObjectAndTheStockFieldUsedByOrderProcessing(String id) throws Exception {
        request(get(INVENTORY + "/items/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("p2"))
                .andExpect(jsonPath("$.name").value("Mechanical Keyboard"))
                .andExpect(jsonPath("$.availableQuantity").value(20))
                .andExpect(jsonPath("$.quantity").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"mOuSe", "wireless"})
    void nameLookupIsCaseInsensitiveAndPartialAndStillReturnsAnArray(String name) throws Exception {
        request(get(INVENTORY + "/items").param("name", name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("p1"));
    }

    @Test
    void queryIdTakesPriorityOverName() throws Exception {
        request(get(INVENTORY + "/items").param("id", "p2").param("name", "mouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("p2"));
    }

    @Test
    void pathIdTakesPriorityOverQueryParameters() throws Exception {
        request(get(INVENTORY + "/items/p2").param("id", "p1").param("name", "mouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("p2"));
    }

    @Test
    void blankFiltersReturnAllItems() throws Exception {
        request(get(INVENTORY + "/items").param("id", " ").param("name", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void blankQueryIdAllowsNameLookup() throws Exception {
        request(get(INVENTORY + "/items").param("id", " ").param("name", "hub"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("p3"));
    }

    @Test
    void missingIdPreservesTheJsonErrorAndNotFoundStatus() throws Exception {
        request(get(INVENTORY + "/items/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.error").value("Item not found: missing"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"p99", "2", "p", "p2x", "%"})
    void idsThatDoNotMatchARowReturnNotFound(String id) throws Exception {
        request(get(INVENTORY + "/items/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void likeWildcardsInNameAreTreatedAsPlainText() throws Exception {
        request(get(INVENTORY + "/items").param("name", "%"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unmatchedNamePreservesTheJsonErrorAndNotFoundStatus() throws Exception {
        request(get(INVENTORY + "/items").param("name", "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.error").value("No items match name: missing"));
    }

    private ResultActions request(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header("Origin", "http://localhost:5173"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }
}
