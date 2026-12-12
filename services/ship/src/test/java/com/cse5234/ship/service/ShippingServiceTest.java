package com.cse5234.ship.service;

import com.cse5234.ship.dto.ShippingRequest;
import com.cse5234.ship.dto.ShippingRequest.Address;
import com.cse5234.ship.mapper.ShippingMapper;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ShippingServiceTest {

    private static final Address ADDRESS = new Address("Ada Lovelace", "281 W Lane Ave", null, "Columbus", "OH", "43210");

    private final ShippingMapper mapper = mock(ShippingMapper.class);
    private final ShippingService service = new ShippingService(mapper);

    private static ShippingRequest request(Integer packets, List<BigDecimal> weights) {
        return new ShippingRequest("CSE5234-STORE-001", "CONF-000042", ADDRESS, packets, weights);
    }

    @Test
    void newShipmentIsSavedWithOnePacketRowPerWeight() {
        doAnswer(call -> {
            call.<ShippingMapper.GeneratedId>getArgument(2).setId(7L);
            return null;
        }).when(mapper).insertShipment(anyString(), any(), any());

        String token = service.startShipment(request(2, List.of(new BigDecimal("2.0"), new BigDecimal("1.0"))));

        assertThat(token).startsWith("SHIP-");
        verify(mapper).insertPacket(7L, 1, new BigDecimal("2.0"));
        verify(mapper).insertPacket(7L, 2, new BigDecimal("1.0"));
    }

    @Test
    void repeatedEventForTheSameOrderReturnsTheExistingToken() {
        when(mapper.findToken("CSE5234-STORE-001", "CONF-000042")).thenReturn("SHIP-existing");

        String token = service.startShipment(request(1, List.of(BigDecimal.ONE)));

        assertThat(token).isEqualTo("SHIP-existing");
        verify(mapper, never()).insertShipment(anyString(), any(), any());
    }

    @Test
    void concurrentDuplicateFallsBackToTheSavedToken() {
        when(mapper.findToken("CSE5234-STORE-001", "CONF-000042")).thenReturn(null, "SHIP-winner");
        doThrow(new DuplicateKeyException("dup")).when(mapper).insertShipment(anyString(), any(), any());

        assertThat(service.startShipment(request(1, List.of(BigDecimal.ONE)))).isEqualTo("SHIP-winner");
        verify(mapper, never()).insertPacket(any(Long.class), any(Integer.class), any());
    }

    @Test
    void packetCountMustMatchTheWeights() {
        assertBadRequest(request(2, List.of(BigDecimal.ONE)));
    }

    @Test
    void packetsAndWeightsMustBePositive() {
        assertBadRequest(request(0, List.of()));
        assertBadRequest(request(1, List.of(BigDecimal.ZERO)));
    }

    @Test
    void addressNeedsAllRequiredFields() {
        Address noZip = new Address("Ada", "1 Main St", null, "Columbus", "OH", " ");
        assertBadRequest(new ShippingRequest("CSE5234-STORE-001", "CONF-1", noZip, 1, List.of(BigDecimal.ONE)));
    }

    @Test
    void businessIdIsRequired() {
        assertBadRequest(new ShippingRequest(null, "CONF-1", ADDRESS, 1, List.of(BigDecimal.ONE)));
    }

    private void assertBadRequest(ShippingRequest request) {
        assertThatThrownBy(() -> service.startShipment(request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(mapper);
    }
}
