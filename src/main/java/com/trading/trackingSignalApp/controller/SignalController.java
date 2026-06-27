package com.trading.trackingSignalApp.controller;

import com.trading.trackingSignalApp.dto.SignalRequestDTO;
import com.trading.trackingSignalApp.dto.SignalResponseDTO;
import com.trading.trackingSignalApp.entity.Signal;
import com.trading.trackingSignalApp.services.SignalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/signal")
@SecurityRequirement(name = "Bearer Authentication")
public class SignalController {

    @Autowired
    private SignalService signalService;



    @Operation(
            summary = "Create Trading Signal",
            description = "Creates a new trading signal after validating entry price, stop loss, target price, and expiry time."
    )@ApiResponses({
            @ApiResponse(responseCode = "201", description = "Signal created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    public ResponseEntity<SignalResponseDTO> createSignal(
            @Valid @RequestBody SignalRequestDTO dto) {
        SignalResponseDTO response = signalService.createSignal(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Get All Signals",
            description = "Returns all trading signals and updates their status using live Binance prices."
    )
    @GetMapping
    public ResponseEntity<List<SignalResponseDTO>> getAllSignals() {
        return ResponseEntity.ok(signalService.getAllSignals());
    }


    @Operation(
            summary = "Get Signal By ID",
            description = "Returns a trading signal by its ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<SignalResponseDTO> getSignalById(@PathVariable Long id) {
        return ResponseEntity.ok(signalService.getSignalById(id));
    }

    @Operation(
            summary = "Delete Signal",
            description = "Deletes a trading signal by its ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSignal(@PathVariable Long id) {
        signalService.deleteSignal(id);
        return ResponseEntity.noContent().build();
    }




}
