package com.cse5234.inventorymanagement.controller;

import com.cse5234.inventorymanagement.dto.Item;
import com.cse5234.inventorymanagement.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InventoryControllerTest {

    private static final String BASE = "/inventory-management/inventory";
    private static final Item LOCKET = new Item("tessera-07", "Silver-Tone Oval Locket", 24.0, 12,
            "tessera/silver-locket.webp", "accessories", "Accessories", "Oval locket");

    private final InventoryService service = mock(InventoryService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();
    }

    @Test
    void listsAllItems() throws Exception {
        when(service.findAll()).thenReturn(List.of(LOCKET));

        mvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("tessera-07"))
                .andExpect(jsonPath("$[0].price").value(24.0))
                .andExpect(jsonPath("$[0].availableQuantity").value(12));
    }

    @Test
    void returnsOneItemById() throws Exception {
        when(service.findById("tessera-07")).thenReturn(Optional.of(LOCKET));

        mvc.perform(get(BASE + "/items/tessera-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Silver-Tone Oval Locket"));
    }

    @Test
    void idQueryParameterLooksUpOneItem() throws Exception {
        when(service.findById("tessera-07")).thenReturn(Optional.of(LOCKET));

        mvc.perform(get(BASE).param("id", "tessera-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("tessera-07"));
    }

    @Test
    void unknownIdIs404() throws Exception {
        when(service.findById("missing")).thenReturn(Optional.empty());

        mvc.perform(get(BASE + "/items/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Item not found: missing"));
    }

    @Test
    void nameSearchWithNoMatchesIs404() throws Exception {
        when(service.findByName("zzz")).thenReturn(List.of());

        mvc.perform(get(BASE).param("name", "zzz"))
                .andExpect(status().isNotFound());
    }

    @Test
    void nameSearchReturnsMatches() throws Exception {
        when(service.findByName("locket")).thenReturn(List.of(LOCKET));

        mvc.perform(get(BASE).param("name", "locket"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
