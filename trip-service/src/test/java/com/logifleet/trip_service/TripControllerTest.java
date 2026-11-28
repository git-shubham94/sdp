package com.logifleet.trip_service;

import com.logifleet.trip_service.controller.TripController;
import com.logifleet.trip_service.entity.Trip;
import com.logifleet.trip_service.service.TripService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit & Integration tests for TripController using AssertJ and Mockito.
 * Follows the AssertJ test pattern without Spring Boot version-dependent MockMvc issues.
 */
@ExtendWith(MockitoExtension.class)
class TripControllerTest {

    @Mock
    private TripService tripService;

    @InjectMocks
    private TripController tripController;

    private Trip sampleTrip() {
        Trip t = new Trip(1L, 2L, "Warehouse A - Bangalore", "Distribution Hub - Chennai", "ASSIGNED");
        return t;
    }

    // ─── GET /api/trips ───────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/trips - returns list of trips")
    void testGetAllTrips() {
        Trip t1 = sampleTrip();
        Trip t2 = new Trip(2L, 3L, "Warehouse B - Pune", "Hub - Hyderabad", "ASSIGNED");

        when(tripService.getAllTrips()).thenReturn(Arrays.asList(t1, t2));

        List<Trip> result = tripController.getAllTrips();

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSource()).isEqualTo("Warehouse A - Bangalore");
        assertThat(result.get(1).getDestination()).isEqualTo("Hub - Hyderabad");
    }

    // ─── GET /api/trips/{id} ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/trips/{id} - 200 OK when found")
    void testGetTripById_Found() {
        Trip t = sampleTrip();
        when(tripService.getTripById(1L)).thenReturn(t);

        ResponseEntity<Trip> response = tripController.getTripById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getVehicleId()).isEqualTo(1L);
        assertThat(response.getBody().getStatus()).isEqualTo("ASSIGNED");
    }

    @Test
    @DisplayName("GET /api/trips/{id} - 404 Not Found when missing")
    void testGetTripById_NotFound() {
        when(tripService.getTripById(999L)).thenReturn(null);

        ResponseEntity<Trip> response = tripController.getTripById(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ─── POST /api/trips ──────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/trips - 200 OK when created")
    void testCreateTrip_Success() {
        Trip input = sampleTrip();
        Trip saved = sampleTrip();

        when(tripService.createTrip(any(Trip.class))).thenReturn(saved);

        ResponseEntity<?> response = tripController.createTrip(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Trip.class);
        Trip body = (Trip) response.getBody();
        assertThat(body.getVehicleId()).isEqualTo(1L);
        assertThat(body.getStatus()).isEqualTo("ASSIGNED");
    }

    @Test
    @DisplayName("POST /api/trips - 400 Bad Request when vehicle not available")
    void testCreateTrip_VehicleUnavailable() {
        Trip input = sampleTrip();

        when(tripService.createTrip(any(Trip.class)))
                .thenThrow(new RuntimeException("Vehicle is not available for a new trip"));

        ResponseEntity<?> response = tripController.createTrip(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Vehicle is not available for a new trip");
    }

    // ─── PUT /api/trips/{id}/start ────────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/trips/{id}/start - 200 OK starts trip")
    void testStartTrip_Success() {
        Trip t = sampleTrip();
        t.setStatus("IN_PROGRESS");

        when(tripService.startTrip(1L)).thenReturn(t);

        ResponseEntity<?> response = tripController.startTrip(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Trip.class);
        Trip body = (Trip) response.getBody();
        assertThat(body.getStatus()).isEqualTo("IN_PROGRESS");
    }

    // ─── PUT /api/trips/{id}/complete ─────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/trips/{id}/complete - 200 OK completes trip")
    void testCompleteTrip_Success() {
        Trip t = sampleTrip();
        t.setStatus("COMPLETED");

        when(tripService.completeTrip(1L)).thenReturn(t);

        ResponseEntity<?> response = tripController.completeTrip(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Trip.class);
        Trip body = (Trip) response.getBody();
        assertThat(body.getStatus()).isEqualTo("COMPLETED");
    }

    // ─── PUT /api/trips/{id}/cancel ───────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/trips/{id}/cancel - 200 OK cancels trip")
    void testCancelTrip_Success() {
        Trip t = sampleTrip();
        t.setStatus("CANCELLED");

        when(tripService.cancelTrip(1L)).thenReturn(t);

        ResponseEntity<?> response = tripController.cancelTrip(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Trip.class);
        Trip body = (Trip) response.getBody();
        assertThat(body.getStatus()).isEqualTo("CANCELLED");
    }

    // ─── DELETE /api/trips/{id} ───────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/trips/{id} - 204 No Content")
    void testDeleteTrip_Success() {
        doNothing().when(tripService).deleteTrip(1L);

        ResponseEntity<Void> response = tripController.deleteTrip(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(tripService, times(1)).deleteTrip(1L);
    }
}
