package com.logifleet.trip_service.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.logifleet.trip_service.dto.VehicleResponse;

/**
 * Feign fallback for VehicleClient in trip-service.
 * Returns safe defaults when vehicle-service is down or unreachable,
 * preventing cascading failures.
 */
@Component
public class VehicleClientFallback implements VehicleClient {

    private static final Logger log =
            LoggerFactory.getLogger(VehicleClientFallback.class);

    @Override
    public VehicleResponse getVehicleById(Long id) {
        log.error("[Trip-Service] VehicleClient fallback triggered: " +
                  "vehicle-service is unavailable for getVehicleById({})", id);
        // Return null so caller can detect the failure and throw a
        // meaningful RuntimeException (matching existing null-checks)
        return null;
    }

    @Override
    public VehicleResponse updateVehicleStatus(Long id, String status) {
        log.error("[Trip-Service] VehicleClient fallback triggered: " +
                  "vehicle-service is unavailable for updateVehicleStatus({}, {})",
                  id, status);
        return null;
    }
}
