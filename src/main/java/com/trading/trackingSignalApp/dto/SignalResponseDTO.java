package com.trading.trackingSignalApp.dto;

import com.trading.trackingSignalApp.enums.Direction;
import com.trading.trackingSignalApp.enums.SignalStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SignalResponseDTO {

    private Long id;
    private String symbol;
    private Direction direction;
    private BigDecimal entryPrice;
    private BigDecimal stopLoss;
    private BigDecimal targetPrice;
    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private LocalDateTime createdAt;
    private SignalStatus status;
    private BigDecimal realizedRoi;
}
