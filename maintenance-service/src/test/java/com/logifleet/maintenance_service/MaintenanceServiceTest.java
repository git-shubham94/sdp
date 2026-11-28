package com.logifleet.maintenance_service;

import com.logifleet.maintenance_service.client.VehicleClient;
import com.logifleet.maintenance_service.dto.VehicleResponse;
import com.logifleet.maintenance_service.entity.Maintenance;
import com.logifleet.maintenance_service.repository.MaintenanceRepository;
import com.logifleet.maintenance_service.service.MaintenanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for MaintenanceService.
 * Uses Mockito mocks — no Spring context, no database required.
 *
 * Maintenance constructor:
 *   Maintenance(vehicleId, maintenanceType, description,
 *               scheduledDate, completedDate, status, cost)
 *
 * Covers:
 *  - getAllMaintenanceRecords
 *  - getMaintenanceById (found + not found)
 *  - getMaintenanceByVehicleId
 *  - createMaintenance (AVAILABLE ok + UNDER_MAINTENANCE + ON_TRIP + not found)
 *  - updateMaintenance (found + not found)
 *  - completeMaintenance (sets COMPLETED + completedDate + resets vehicle)
 *  - deleteMaintenance
 */
@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private VehicleClient vehicleClient;

    @InjectMocks
    private MaintenanceService maintenanceService;

    private Maintenance maintenance;
    private VehicleResponse availableVehicle;

    @BeforeEach
    void setUp() {
        // Maintenance(vehicleId, type, desc, scheduledDate, completedDate, status, cost)
        maintenance = new Maintenance(
                1L, "OIL_CHANGE", "Routine oil change",
                LocalDate.now(), null, "PENDING", 500.0);

        availableVehicle = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "AVAILABLE", "Bangalore");
    }

    // ─── getAllMaintenanceRecords ──────────────────────────────────────────────

    @Test
    @DisplayName("getAllMaintenanceRecords: returns list")
    void getAllRecords_returnsList() {
        when(maintenanceRepository.findAll()).thenReturn(List.of(maintenance));
        assertThat(maintenanceService.getAllMaintenanceRecords()).hasSize(1);
    }

    // ─── getMaintenanceById ───────────────────────────────────────────────────

    @Test
    @DisplayName("getMaintenanceById: returns record when found")
    void getById_found() {
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(maintenance));
        assertThat(maintenanceService.getMaintenanceById(1L)).isNotNull();
    }

    @Test
    @DisplayName("getMaintenanceById: returns null when not found")
    void getById_notFound() {
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(maintenanceService.getMaintenanceById(99L)).isNull();
    }

    // ─── getMaintenanceByVehicleId ────────────────────────────────────────────

    @Test
    @DisplayName("getMaintenanceByVehicleId: returns vehicle history")
    void getByVehicleId_returnsList() {
        when(maintenanceRepository.findByVehicleId(1L)).thenReturn(List.of(maintenance));
        assertThat(maintenanceService.getMaintenanceByVehicleId(1L)).hasSize(1);
    }

    // ─── createMaintenance ────────────────────────────────────────────────────

    @Test
    @DisplayName("createMaintenance: AVAILABLE vehicle creates record and sets UNDER_MAINTENANCE")
    void createMaintenance_availableVehicle_createsRecord() {
        when(vehicleClient.getVehicleById(1L)).thenReturn(availableVehicle);
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        when(vehicleClient.updateVehicleStatus(anyLong(), anyString()))
                .thenReturn(availableVehicle);

        Maintenance result = maintenanceService.createMaintenance(maintenance);

        assertThat(result).isNotNull();
        verify(vehicleClient).updateVehicleStatus(1L, "UNDER_MAINTENANCE");
    }

    @Test
    @DisplayName("createMaintenance: vehicle already UNDER_MAINTENANCE throws exception")
    void createMaintenance_alreadyUnderMaintenance_throwsException() {
        VehicleResponse m = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "UNDER_MAINTENANCE", "Bangalore");
        when(vehicleClient.getVehicleById(1L)).thenReturn(m);

        assertThatThrownBy(() -> maintenanceService.createMaintenance(maintenance))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already under maintenance");
    }

    @Test
    @DisplayName("createMaintenance: vehicle ON_TRIP throws exception")
    void createMaintenance_vehicleOnTrip_throwsException() {
        VehicleResponse onTrip = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "ON_TRIP", "Bangalore");
        when(vehicleClient.getVehicleById(1L)).thenReturn(onTrip);

        assertThatThrownBy(() -> maintenanceService.createMaintenance(maintenance))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ON_TRIP");
    }

    @Test
    @DisplayName("createMaintenance: vehicle not found throws exception")
    void createMaintenance_vehicleNotFound_throwsException() {
        when(vehicleClient.getVehicleById(1L)).thenReturn(null);

        assertThatThrownBy(() -> maintenanceService.createMaintenance(maintenance))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vehicle not found");
    }

    // ─── updateMaintenance ────────────────────────────────────────────────────

    @Test
    @DisplayName("updateMaintenance: found record is updated and saved")
    void updateMaintenance_found_updatesRecord() {
        Maintenance updated = new Maintenance(
                1L, "TYRE_CHANGE", "Replacing tyres",
                LocalDate.now(), null, "PENDING", 2000.0);

        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);

        Maintenance result = maintenanceService.updateMaintenance(1L, updated);

        assertThat(result).isNotNull();
        verify(maintenanceRepository).save(maintenance);
    }

    @Test
    @DisplayName("updateMaintenance: not found returns null")
    void updateMaintenance_notFound_returnsNull() {
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(maintenanceService.updateMaintenance(99L, maintenance)).isNull();
    }

    // ─── completeMaintenance ──────────────────────────────────────────────────

    @Test
    @DisplayName("completeMaintenance: sets COMPLETED + completedDate, resets vehicle to AVAILABLE")
    void completeMaintenance_found_completesAndResetsVehicle() {
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(maintenance));
        when(maintenanceRepository.save(any(Maintenance.class))).thenReturn(maintenance);
        when(vehicleClient.updateVehicleStatus(anyLong(), anyString()))
                .thenReturn(availableVehicle);

        Maintenance result = maintenanceService.completeMaintenance(1L);

        assertThat(result).isNotNull();
        assertThat(maintenance.getStatus()).isEqualTo("COMPLETED");
        assertThat(maintenance.getCompletedDate()).isNotNull();
        verify(vehicleClient).updateVehicleStatus(1L, "AVAILABLE");
    }

    @Test
    @DisplayName("completeMaintenance: not found returns null")
    void completeMaintenance_notFound_returnsNull() {
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(maintenanceService.completeMaintenance(99L)).isNull();
    }

    // ─── deleteMaintenance ────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteMaintenance: invokes repository deleteById")
    void deleteMaintenance_invokesRepository() {
        doNothing().when(maintenanceRepository).deleteById(1L);
        maintenanceService.deleteMaintenance(1L);
        verify(maintenanceRepository).deleteById(1L);
    }
}
