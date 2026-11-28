package com.logifleet.vehicle_service;

import com.logifleet.vehicle_service.entity.Vehicle;
import com.logifleet.vehicle_service.repository.VehicleRepository;
import com.logifleet.vehicle_service.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for VehicleService.
 * Uses Mockito mocks — no Spring context, no database required.
 *
 * Covers:
 *  - getAllVehicles
 *  - getVehicleById (found + not found)
 *  - createVehicle
 *  - updateVehicle (found + not found)
 *  - updateVehicleStatus (found + not found)
 *  - deleteVehicle
 */
@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        vehicle = new Vehicle("KA01AB1234", "Tata Ace", "AVAILABLE", "Bangalore");
    }

    // ─── getAllVehicles ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllVehicles: returns list of vehicles")
    void getAllVehicles_returnsList() {

        when(vehicleRepository.findAll()).thenReturn(List.of(vehicle));

        List<Vehicle> result = vehicleService.getAllVehicles();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRegistrationNumber()).isEqualTo("KA01AB1234");
    }

    @Test
    @DisplayName("getAllVehicles: returns empty list when no vehicles")
    void getAllVehicles_emptyList() {

        when(vehicleRepository.findAll()).thenReturn(List.of());

        assertThat(vehicleService.getAllVehicles()).isEmpty();
    }

    // ─── getVehicleById ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getVehicleById: returns vehicle when found")
    void getVehicleById_found() {

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        Vehicle result = vehicleService.getVehicleById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getModel()).isEqualTo("Tata Ace");
    }

    @Test
    @DisplayName("getVehicleById: returns null when not found")
    void getVehicleById_notFound() {

        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        Vehicle result = vehicleService.getVehicleById(99L);

        assertThat(result).isNull();
    }

    // ─── createVehicle ────────────────────────────────────────────────────────

    @Test
    @DisplayName("createVehicle: saves and returns vehicle")
    void createVehicle_savesAndReturns() {

        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);

        Vehicle result = vehicleService.createVehicle(vehicle);

        verify(vehicleRepository).save(vehicle);
        assertThat(result.getStatus()).isEqualTo("AVAILABLE");
    }

    // ─── updateVehicle ────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateVehicle: updates and returns updated vehicle")
    void updateVehicle_found_updatesAndReturns() {

        Vehicle updated = new Vehicle("KA01AB1234", "Tata Ace", "ON_TRIP", "Mysore");
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        Vehicle result = vehicleService.updateVehicle(1L, updated);

        assertThat(result).isNotNull();
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    @DisplayName("updateVehicle: returns null when vehicle not found")
    void updateVehicle_notFound_returnsNull() {

        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        Vehicle result = vehicleService.updateVehicle(99L, vehicle);

        assertThat(result).isNull();
        verify(vehicleRepository, never()).save(any());
    }

    // ─── updateVehicleStatus ──────────────────────────────────────────────────

    @Test
    @DisplayName("updateVehicleStatus: updates status field only")
    void updateVehicleStatus_found_updatesStatus() {

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        Vehicle result = vehicleService.updateVehicleStatus(1L, "UNDER_MAINTENANCE");

        assertThat(result).isNotNull();
        assertThat(vehicle.getStatus()).isEqualTo("UNDER_MAINTENANCE");
    }

    @Test
    @DisplayName("updateVehicleStatus: returns null when vehicle not found")
    void updateVehicleStatus_notFound_returnsNull() {

        when(vehicleRepository.findById(99L)).thenReturn(Optional.empty());

        Vehicle result = vehicleService.updateVehicleStatus(99L, "AVAILABLE");

        assertThat(result).isNull();
    }

    // ─── deleteVehicle ────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteVehicle: invokes repository deleteById")
    void deleteVehicle_invokesRepository() {

        doNothing().when(vehicleRepository).deleteById(1L);

        vehicleService.deleteVehicle(1L);

        verify(vehicleRepository).deleteById(1L);
    }
}
