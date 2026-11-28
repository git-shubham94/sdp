package com.logifleet.trip_service;

import com.logifleet.trip_service.client.VehicleClient;
import com.logifleet.trip_service.dto.VehicleResponse;
import com.logifleet.trip_service.entity.Trip;
import com.logifleet.trip_service.repository.TripRepository;
import com.logifleet.trip_service.service.TripService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TripService.
 * Uses Mockito mocks — no Spring context, no database required.
 *
 * Trip constructor: Trip(vehicleId, driverId, source, destination, status)
 *
 * Covers:
 *  - getAllTrips
 *  - getTripById (found + not found)
 *  - createTrip (AVAILABLE ok + UNDER_MAINTENANCE + ON_TRIP + vehicle not found)
 *  - startTrip  (ASSIGNED→IN_PROGRESS + wrong status + not found)
 *  - completeTrip (IN_PROGRESS→COMPLETED + wrong status)
 *  - cancelTrip (ASSIGNED cancel + IN_PROGRESS cancel + COMPLETED throws)
 *  - deleteTrip
 */
@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private VehicleClient vehicleClient;

    @InjectMocks
    private TripService tripService;

    // vehicleId=1L, driverId=10L
    private Trip trip;
    private VehicleResponse availableVehicle;

    @BeforeEach
    void setUp() {
        // Trip(vehicleId, driverId, source, destination, status)
        trip = new Trip(1L, 10L, "Bangalore", "Mysore", "ASSIGNED");

        availableVehicle = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "AVAILABLE", "Bangalore");
    }

    // ─── getAllTrips ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllTrips: returns list of trips")
    void getAllTrips_returnsList() {
        when(tripRepository.findAll()).thenReturn(List.of(trip));
        assertThat(tripService.getAllTrips()).hasSize(1);
    }

    // ─── getTripById ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTripById: returns trip when found")
    void getTripById_found() {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        assertThat(tripService.getTripById(1L)).isNotNull();
    }

    @Test
    @DisplayName("getTripById: returns null when not found")
    void getTripById_notFound() {
        when(tripRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(tripService.getTripById(99L)).isNull();
    }

    // ─── createTrip ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("createTrip: AVAILABLE vehicle creates trip with ASSIGNED status")
    void createTrip_availableVehicle_createsAssigned() {
        // vehicleId=1L on the trip object
        when(vehicleClient.getVehicleById(1L)).thenReturn(availableVehicle);
        when(tripRepository.save(any(Trip.class))).thenReturn(trip);

        Trip result = tripService.createTrip(trip);

        assertThat(trip.getStatus()).isEqualTo("ASSIGNED");
        verify(tripRepository).save(trip);
    }

    @Test
    @DisplayName("createTrip: UNDER_MAINTENANCE vehicle throws exception")
    void createTrip_vehicleUnderMaintenance_throwsException() {
        VehicleResponse maintenanceVehicle = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "UNDER_MAINTENANCE", "Bangalore");
        when(vehicleClient.getVehicleById(1L)).thenReturn(maintenanceVehicle);

        assertThatThrownBy(() -> tripService.createTrip(trip))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("UNDER_MAINTENANCE");
    }

    @Test
    @DisplayName("createTrip: ON_TRIP vehicle throws exception")
    void createTrip_vehicleOnTrip_throwsException() {
        VehicleResponse onTripVehicle = new VehicleResponse(
                1L, "KA01AB1234", "Tata Ace", "ON_TRIP", "Bangalore");
        when(vehicleClient.getVehicleById(1L)).thenReturn(onTripVehicle);

        assertThatThrownBy(() -> tripService.createTrip(trip))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ON_TRIP");
    }

    @Test
    @DisplayName("createTrip: vehicle not found throws exception")
    void createTrip_vehicleNotFound_throwsException() {
        when(vehicleClient.getVehicleById(1L)).thenReturn(null);

        assertThatThrownBy(() -> tripService.createTrip(trip))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Vehicle not found");
    }

    // ─── startTrip ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("startTrip: ASSIGNED trip transitions to IN_PROGRESS")
    void startTrip_assignedTrip_becomesInProgress() {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenReturn(trip);
        when(vehicleClient.updateVehicleStatus(anyLong(), anyString()))
                .thenReturn(availableVehicle);

        Trip result = tripService.startTrip(1L);

        assertThat(result).isNotNull();
        assertThat(trip.getStatus()).isEqualTo("IN_PROGRESS");
        verify(vehicleClient).updateVehicleStatus(1L, "ON_TRIP");
    }

    @Test
    @DisplayName("startTrip: non-ASSIGNED trip throws exception")
    void startTrip_nonAssignedTrip_throwsException() {
        trip.setStatus("IN_PROGRESS");
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> tripService.startTrip(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("cannot be started");
    }

    @Test
    @DisplayName("startTrip: trip not found returns null")
    void startTrip_tripNotFound_returnsNull() {
        when(tripRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(tripService.startTrip(99L)).isNull();
    }

    // ─── completeTrip ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("completeTrip: IN_PROGRESS trip transitions to COMPLETED")
    void completeTrip_inProgressTrip_becomesCompleted() {
        trip.setStatus("IN_PROGRESS");
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenReturn(trip);
        when(vehicleClient.updateVehicleStatus(anyLong(), anyString()))
                .thenReturn(availableVehicle);

        Trip result = tripService.completeTrip(1L);

        assertThat(result).isNotNull();
        assertThat(trip.getStatus()).isEqualTo("COMPLETED");
        verify(vehicleClient).updateVehicleStatus(1L, "AVAILABLE");
    }

    @Test
    @DisplayName("completeTrip: ASSIGNED (not started) trip throws exception")
    void completeTrip_assignedTrip_throwsException() {
        // trip.status = ASSIGNED (from setUp)
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> tripService.completeTrip(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("cannot be completed");
    }

    // ─── cancelTrip ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("cancelTrip: ASSIGNED trip cancels — no vehicle status update")
    void cancelTrip_assignedTrip_cancelledNoVehicleUpdate() {
        // trip.status = ASSIGNED (from setUp)
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenReturn(trip);

        Trip result = tripService.cancelTrip(1L);

        assertThat(trip.getStatus()).isEqualTo("CANCELLED");
        // Vehicle was never ON_TRIP so no reset call expected
        verify(vehicleClient, never()).updateVehicleStatus(anyLong(), anyString());
    }

    @Test
    @DisplayName("cancelTrip: IN_PROGRESS trip cancels and resets vehicle to AVAILABLE")
    void cancelTrip_inProgressTrip_resetsVehicle() {
        trip.setStatus("IN_PROGRESS");
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenReturn(trip);
        when(vehicleClient.updateVehicleStatus(anyLong(), anyString()))
                .thenReturn(availableVehicle);

        Trip result = tripService.cancelTrip(1L);

        assertThat(trip.getStatus()).isEqualTo("CANCELLED");
        verify(vehicleClient).updateVehicleStatus(1L, "AVAILABLE");
    }

    @Test
    @DisplayName("cancelTrip: COMPLETED trip throws exception")
    void cancelTrip_completedTrip_throwsException() {
        trip.setStatus("COMPLETED");
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));

        assertThatThrownBy(() -> tripService.cancelTrip(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("cannot be cancelled");
    }

    // ─── deleteTrip ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteTrip: invokes repository deleteById")
    void deleteTrip_invokesRepository() {
        doNothing().when(tripRepository).deleteById(1L);
        tripService.deleteTrip(1L);
        verify(tripRepository).deleteById(1L);
    }
}
