package com.trading.trackingSignalApp.entity;

import com.trading.trackingSignalApp.enums.Direction;
import com.trading.trackingSignalApp.enums.SignalStatus;
import jakarta.persistence.*;
import lombok.Data;


import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "signals")
@Data
public class Signal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    private BigDecimal entryPrice;
    private BigDecimal stopLoss;
    private BigDecimal targetPrice;

    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private SignalStatus status;

    private BigDecimal realizedRoi; // nullable
}
