package com.trading.trackingSignalApp.dto;


import com.trading.trackingSignalApp.enums.Direction;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Request payload for creating a trading signal")
public class SignalRequestDTO {

    @Schema(
            description = "Trading pair",
            example = "BTCUSDT"
    )
    @NotBlank
    private String symbol;

    @Schema(
            description = "BUY or SELL",
            example = "BUY"
    )
    @NotNull
    private Direction direction;

    @Schema(
            description = "Entry price",
            example = "100000"
    )
    @NotNull @Positive
    private BigDecimal entryPrice;

    @Schema(
            description = "Stop loss price",
            example = "95000"
    )
    @NotNull @Positive
    private BigDecimal stopLoss;

    @Schema(
            description = "Target price",
            example = "110000"
    )
    @NotNull @Positive
    private BigDecimal targetPrice;

    @NotNull
    private LocalDateTime entryTime;

    @NotNull
    private LocalDateTime expiryTime;
}