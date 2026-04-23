package com.bytebusters.bytebusters_backend.shared.status;

import com.bytebusters.bytebusters_backend.shared.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/status")
public class ApiStatusController {

    @GetMapping
    public ResponseEntity<ApiResponse<ApiStatusData>> getApiStatus() {
        ApiStatusData data = new ApiStatusData(
                ApiState.RUNNING,
                "La API esta corriendo correctamente",
                Instant.now()
        );

        ApiResponse<ApiStatusData> response = ApiResponse.ok(
                HttpStatus.OK.value(),
                "Estado de la API obtenido correctamente",
                data
        );

        return ResponseEntity.ok(response);
    }

    public enum ApiState {
        STARTING,
        RUNNING,
        DEGRADED,
        MAINTENANCE,
        DOWN
    }

    public record ApiStatusData(
            ApiState status,
            String detail,
            Instant checkedAt
    ) {
    }
}
