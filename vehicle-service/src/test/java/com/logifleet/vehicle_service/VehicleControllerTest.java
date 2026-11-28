package com.logifleet.vehicle_service;

import com.logifleet.vehicle_service.controller.VehicleController;
import com.logifleet.vehicle_service.entity.Vehicle;
import com.logifleet.vehicle_service.service.VehicleService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit & Integration tests for VehicleController using AssertJ and Mockito.
 * Follows the AssertJ test pattern without Spring Boot version-dependent MockMvc issues.
 */
@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {

    @Mock
    private VehicleService vehicleService;

    @InjectMocks
    private VehicleController vehicleController;

    private Vehicle sampleVehicle() {
        Vehicle v = new Vehicle("KA01AB1234", "Tata Ace", "AVAILABLE", "Bangalore");
        return v;
    }

    // ─── GET /api/vehicles ────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/vehicles - returns list of vehicles")
    void testGetAllVehicles() {
        Vehicle v1 = sampleVehicle();
        Vehicle v2 = new Vehicle("KA02CD5678", "Eicher Pro", "AVAILABLE", "Mysore");

        when(vehicleService.getAllVehicles()).thenReturn(Arrays.asList(v1, v2));

        List<Vehicle> result = vehicleController.getAllVehicles();

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getRegistrationNumber()).isEqualTo("KA01AB1234");
        assertThat(result.get(1).getRegistrationNumber()).isEqualTo("KA02CD5678");
    }

    // ─── GET /api/vehicles/{id} ───────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/vehicles/{id} - 200 OK when found")
    void testGetVehicleById_Found() {
        Vehicle v = sampleVehicle();
        when(vehicleService.getVehicleById(1L)).thenReturn(v);

        ResponseEntity<Vehicle> response = vehicleController.getVehicleById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getModel()).isEqualTo("Tata Ace");
        assertThat(response.getBody().getStatus()).isEqualTo("AVAILABLE");
    }

    @Test
    @DisplayName("GET /api/vehicles/{id} - 404 Not Found when missing")
    void testGetVehicleById_NotFound() {
        when(vehicleService.getVehicleById(999L)).thenReturn(null);

        ResponseEntity<Vehicle> response = vehicleController.getVehicleById(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ─── POST /api/vehicles ───────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/vehicles - 200 OK when created")
    void testCreateVehicle_Success() {
        Vehicle input = sampleVehicle();
        Vehicle saved = sampleVehicle();

        when(vehicleService.createVehicle(any(Vehicle.class))).thenReturn(saved);

        ResponseEntity<Vehicle> response = vehicleController.createVehicle(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRegistrationNumber()).isEqualTo("KA01AB1234");
    }

    // ─── PUT /api/vehicles/{id} ───────────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/vehicles/{id} - 200 OK when updated")
    void testUpdateVehicle_Found() {
        Vehicle updatedData = new Vehicle("KA01AB1234", "Tata Ultra", "AVAILABLE", "Chennai");

        when(vehicleService.updateVehicle(eq(1L), any(Vehicle.class))).thenReturn(updatedData);

        ResponseEntity<Vehicle> response = vehicleController.updateVehicle(1L, updatedData);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getModel()).isEqualTo("Tata Ultra");
        assertThat(response.getBody().getLocation()).isEqualTo("Chennai");
    }

    @Test
    @DisplayName("PUT /api/vehicles/{id} - 404 Not Found when missing")
    void testUpdateVehicle_NotFound() {
        Vehicle input = sampleVehicle();
        when(vehicleService.updateVehicle(eq(999L), any(Vehicle.class))).thenReturn(null);

        ResponseEntity<Vehicle> response = vehicleController.updateVehicle(999L, input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ─── PUT /api/vehicles/{id}/status ────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/vehicles/{id}/status - 200 OK updates status")
    void testUpdateVehicleStatus_Found() {
        Vehicle v = sampleVehicle();
        v.setStatus("UNDER_MAINTENANCE");

        when(vehicleService.updateVehicleStatus(1L, "UNDER_MAINTENANCE")).thenReturn(v);

        ResponseEntity<Vehicle> response = vehicleController.updateVehicleStatus(1L, "UNDER_MAINTENANCE");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("UNDER_MAINTENANCE");
    }

    @Test
    @DisplayName("PUT /api/vehicles/{id}/status - 404 Not Found when missing")
    void testUpdateVehicleStatus_NotFound() {
        when(vehicleService.updateVehicleStatus(999L, "IN_TRANSIT")).thenReturn(null);

        ResponseEntity<Vehicle> response = vehicleController.updateVehicleStatus(999L, "IN_TRANSIT");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ─── DELETE /api/vehicles/{id} ────────────────────────────────────────────

@Test
@DisplayName("DEMO - Intentionally failing assertion")
void testIntentionalFailure() {

    Vehicle vehicle = sampleVehicle();

    // Deliberately incorrect expectation to demonstrate JUnit failure
    assertThat(vehicle.getModel()).isEqualTo("Mahindra Truck");
}

    @Test
    @DisplayName("DELETE /api/vehicles/{id} - 204 No Content")
    void testDeleteVehicle_Success() {
        doNothing().when(vehicleService).deleteVehicle(1L);

        ResponseEntity<Void> response = vehicleController.deleteVehicle(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(vehicleService, times(1)).deleteVehicle(1L);
    }
}
