package com.cse5234.inventorymanagement.service;

import com.cse5234.inventorymanagement.dto.Item;
import com.cse5234.inventorymanagement.mapper.InventoryMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InventoryServiceTest {

    private static final Item JACKET = new Item("tessera-01", "Forest Green Varsity Jacket", 68.0, 15,
            "tessera/varsity-jacket.webp", "vintage-clothing", "Vintage Clothing", "Wool-style jacket");

    private final InventoryMapper mapper = mock(InventoryMapper.class);
    private final InventoryService service = new InventoryService(mapper);

    @Test
    void findAllReturnsEveryItem() {
        when(mapper.findAll()).thenReturn(List.of(JACKET));

        assertThat(service.findAll()).containsExactly(JACKET);
    }

    @Test
    void findByIdTrimsAndLowerCasesTheProductId() {
        when(mapper.findById("tessera-01")).thenReturn(Optional.of(JACKET));

        assertThat(service.findById("  TESSERA-01 ")).contains(JACKET);
    }

    @Test
    void findByIdIsEmptyForUnknownProducts() {
        when(mapper.findById("nope")).thenReturn(Optional.empty());

        assertThat(service.findById("nope")).isEmpty();
    }

    @Test
    void findByNameBuildsACaseInsensitiveContainsPattern() {
        service.findByName("Jacket");

        verify(mapper).findByName("%jacket%");
    }

    @Test
    void findByNameEscapesLikeWildcards() {
        service.findByName("50%_off!");

        verify(mapper).findByName("%50!%!_off!!%");
    }
}
