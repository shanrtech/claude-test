package com.bos.t24.controller;

import com.bos.t24.constants.ErrorCode;
import com.bos.t24.exception.ServiceUnavailableException;
import com.bos.t24.payload.HoldingRequest;
import com.bos.t24.payload.HoldingResponse;
import com.bos.t24.properties.MaintenanceProperties;
import com.bos.t24.scheduler.MaintenanceWindowStateScheduler;
import com.bos.t24.service.ClientHoldingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ClientHoldingsController {

    private final JsonMapper jsonMapper;
    private final ClientHoldingsService clientHoldingsService;
    private final MaintenanceWindowStateScheduler maintenanceWindowService;
    private final MaintenanceProperties maintenanceProperties;

    @PostMapping("/cb-holdings")
    public CompletableFuture<ResponseEntity<HoldingResponse>> getClientHoldings(
            @Valid @RequestBody HoldingRequest holdingRequest) {

        String json = jsonMapper.writeValueAsString(holdingRequest);

        log.info("Holding request payload: {}", json);

        boolean inMaintenance = maintenanceWindowService.isInMaintenanceWindow();

        log.info("Maintenance status: {}", inMaintenance ?
                "CURRENTLY IN MAINTENANCE" : "NOT IN MAINTENANCE");

        if (inMaintenance) {
            log.info("[MAINTENANCE] System is currently in a maintenance window.");
            throw new ServiceUnavailableException(
                    ErrorCode.SERVICE_UNAVAILABLE,
                    maintenanceProperties.windows().stream().toList()
            );
        }

        return clientHoldingsService
                .getClientHoldings(holdingRequest)
                .thenApply(response -> {

                    String responseStr = jsonMapper.writeValueAsString(response);

                    log.info("Final response: \n{}", responseStr);

                    return ResponseEntity.ok(response);
                });
    }
}
