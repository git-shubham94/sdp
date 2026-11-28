package com.logifleet.maintenance_service;

import com.logifleet.maintenance_service.controller.MaintenanceController;
import com.logifleet.maintenance_service.entity.Maintenance;
import com.logifleet.maintenance_service.service.MaintenanceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit & Integration tests for MaintenanceController using AssertJ and Mockito.
 * Follows the AssertJ test pattern without Spring Boot version-dependent MockMvc issues.
 */
@ExtendWith(MockitoExtension.class)
class MaintenanceControllerTest {

    @Mock
    private MaintenanceService maintenanceService;

    @InjectMocks
    private MaintenanceController maintenanceController;

    private Maintenance sampleMaintenance() {
        return new Maintenance(
                1L,
                "PREVENTIVE",
                "Oil change and brake pad inspection",
                LocalDate.now(),
                null,
                "SCHEDULED",
                350.0
        );
    }

    // ─── GET /api/maintenance ─────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/maintenance - returns list of maintenance records")
    void testGetAllMaintenanceRecords() {
        Maintenance m1 = sampleMaintenance();
        Maintenance m2 = new Maintenance(
                2L,
                "CORRECTIVE",
                "Tire replacement",
                LocalDate.now(),
                null,
                "SCHEDULED",
                500.0
        );

        when(maintenanceService.getAllMaintenanceRecords()).thenReturn(Arrays.asList(m1, m2));

        List<Maintenance> result = maintenanceController.getAllMaintenanceRecords();

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDescription()).isEqualTo("Oil change and brake pad inspection");
        assertThat(result.get(1).getDescription()).isEqualTo("Tire replacement");
    }

    // ─── GET /api/maintenance/{id} ────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/maintenance/{id} - 200 OK when found")
    void testGetMaintenanceById_Found() {
        Maintenance m = sampleMaintenance();
        when(maintenanceService.getMaintenanceById(1L)).thenReturn(m);

        ResponseEntity<Maintenance> response = maintenanceController.getMaintenanceById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCost()).isEqualTo(350.0);
        assertThat(response.getBody().getMaintenanceType()).isEqualTo("PREVENTIVE");
    }

    @Test
    @DisplayName("GET /api/maintenance/{id} - 404 Not Found when missing")
    void testGetMaintenanceById_NotFound() {
        when(maintenanceService.getMaintenanceById(999L)).thenReturn(null);

        ResponseEntity<Maintenance> response = maintenanceController.getMaintenanceById(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ─── GET /api/maintenance/vehicle/{vehicleId} ─────────────────────────────

    @Test
    @DisplayName("GET /api/maintenance/vehicle/{vId} - returns vehicle maintenance history")
    void testGetMaintenanceByVehicleId() {
        Maintenance m1 = sampleMaintenance();
        when(maintenanceService.getMaintenanceByVehicleId(1L)).thenReturn(List.of(m1));

        List<Maintenance> result = maintenanceController.getMaintenanceByVehicleId(1L);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getVehicleId()).isEqualTo(1L);
    }

    // ─── POST /api/maintenance ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/maintenance - 200 OK creates maintenance")
    void testCreateMaintenance_Success() {
        Maintenance input = sampleMaintenance();
        Maintenance saved = sampleMaintenance();

        when(maintenanceService.createMaintenance(any(Maintenance.class))).thenReturn(saved);

        ResponseEntity<?> response = maintenanceController.createMaintenance(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Maintenance.class);
        Maintenance body = (Maintenance) response.getBody();
        assertThat(body.getVehicleId()).isEqualTo(1L);
        assertThat(body.getStatus()).isEqualTo("SCHEDULED");
    }

    @Test
    @DisplayName("POST /api/maintenance - 400 Bad Request when vehicle is already under maintenance")
    void testCreateMaintenance_VehicleAlreadyUnderMaintenance() {
        Maintenance input = sampleMaintenance();

        when(maintenanceService.createMaintenance(any(Maintenance.class)))
                .thenThrow(new RuntimeException("Vehicle is already under maintenance"));

        ResponseEntity<?> response = maintenanceController.createMaintenance(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Vehicle is already under maintenance");
    }

    // ─── PUT /api/maintenance/{id}/complete ───────────────────────────────────

    @Test
    @DisplayName("PUT /api/maintenance/{id}/complete - 200 OK completes maintenance")
    void testCompleteMaintenance_Success() {
        Maintenance m = sampleMaintenance();
        m.setStatus("COMPLETED");

        when(maintenanceService.completeMaintenance(1L)).thenReturn(m);

        ResponseEntity<?> response = maintenanceController.completeMaintenance(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Maintenance.class);
        Maintenance body = (Maintenance) response.getBody();
        assertThat(body.getStatus()).isEqualTo("COMPLETED");
    }

    @Test
    @DisplayName("PUT /api/maintenance/{id}/complete - 404 Not Found when missing")
    void testCompleteMaintenance_NotFound() {
        when(maintenanceService.completeMaintenance(999L)).thenReturn(null);

        ResponseEntity<?> response = maintenanceController.completeMaintenance(999L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ─── DELETE /api/maintenance/{id} ─────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/maintenance/{id} - 204 No Content")
    void testDeleteMaintenance_Success() {
        doNothing().when(maintenanceService).deleteMaintenance(1L);

        ResponseEntity<Void> response = maintenanceController.deleteMaintenance(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(maintenanceService, times(1)).deleteMaintenance(1L);
    }
}
