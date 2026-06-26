package com.trading.trackingSignalApp.services;

import com.trading.trackingSignalApp.client.BinanceClient;
import com.trading.trackingSignalApp.dto.SignalRequestDTO;
import com.trading.trackingSignalApp.dto.SignalResponseDTO;
import com.trading.trackingSignalApp.entity.Signal;
import com.trading.trackingSignalApp.enums.Direction;
import com.trading.trackingSignalApp.enums.SignalStatus;
import com.trading.trackingSignalApp.repository.SignalRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SignalService {


    @Autowired
    private BinanceClient binanceClient;

    @Autowired
    private SignalRepository signalRepository;

    @Autowired
    private ModelMapper modelMapper;



    public SignalResponseDTO createSignal(SignalRequestDTO dto) {

        validateTimeRules(dto);
        validatePriceRules(dto);

        Signal signal = modelMapper.map(dto, Signal.class);

        signal.setStatus(SignalStatus.OPEN);
        signal.setCreatedAt(LocalDateTime.now());

        System.out.println("Before Save");
        System.out.println(signal);

        Signal saved = signalRepository.save(signal);

        System.out.println("After Save");
        System.out.println(saved);

        return modelMapper.map(saved, SignalResponseDTO.class);
    }


    public List<SignalResponseDTO> getAllSignals() {
        return signalRepository.findAll()
                .stream()
                .map(signal -> {
                    evaluateIfOpen(signal);
                    return modelMapper.map(signal, SignalResponseDTO.class);
                })
                .collect(Collectors.toList());
    }


    public SignalResponseDTO getSignalById(Long id) {
        Signal signal = findSignalOrThrow(id);
        evaluateIfOpen(signal);

        return modelMapper.map(signal, SignalResponseDTO.class);
    }


    public void deleteSignal(Long id) {
        Signal signal = findSignalOrThrow(id);
        signalRepository.delete(signal);
    }

    // ─── PRIVATE HELPERS ──────────────────────────────────────

    private Signal findSignalOrThrow(Long id) {
        return signalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signal not found with id: " + id));
    }

    // Only evaluate if signal is still OPEN
    private void evaluateIfOpen(Signal signal) {

        if (signal.getStatus() != SignalStatus.OPEN) {
            return;
        }

        evaluateSignalStatus(signal);
    }

    // Core status evaluation logic
    private void evaluateSignalStatus(Signal signal) {

        LocalDateTime now = LocalDateTime.now();

        // Check expiry first
        if (now.isAfter(signal.getExpiryTime())) {
            signal.setStatus(SignalStatus.EXPIRED);
            signalRepository.save(signal);
            return;
        }

        // Fetch live price from Binance
        BigDecimal currentPrice = binanceClient.getCurrentPrice(signal.getSymbol());

        SignalStatus newStatus = null;

        if (signal.getDirection() == Direction.BUY) {

            if (currentPrice.compareTo(signal.getTargetPrice()) >= 0) {
                newStatus = SignalStatus.TARGET_HIT;
            } else if (currentPrice.compareTo(signal.getStopLoss()) <= 0) {
                newStatus = SignalStatus.STOPLOSS_HIT;
            }

        } else {

            if (currentPrice.compareTo(signal.getTargetPrice()) <= 0) {
                newStatus = SignalStatus.TARGET_HIT;
            } else if (currentPrice.compareTo(signal.getStopLoss()) >= 0) {
                newStatus = SignalStatus.STOPLOSS_HIT;
            }
        }

        // If status changed, calculate ROI and save
        if (newStatus != null) {

            signal.setStatus(newStatus);
            signal.setRealizedRoi(calculateRoi(signal, currentPrice));

            signalRepository.save(signal);
        }
    }

    // ROI calculation
    private BigDecimal calculateRoi(Signal signal, BigDecimal currentPrice) {

        BigDecimal roi;

        if (signal.getDirection() == Direction.BUY) {

            roi = currentPrice.subtract(signal.getEntryPrice())
                    .divide(signal.getEntryPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

        } else {

            roi = signal.getEntryPrice().subtract(currentPrice)
                    .divide(signal.getEntryPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return roi.setScale(2, RoundingMode.HALF_UP);
    }

    // ─── VALIDATIONS ──────────────────────────────────────────

    private void validateTimeRules(SignalRequestDTO dto) {

        LocalDateTime now = LocalDateTime.now();

        if (dto.getEntryTime().isBefore(now.minusHours(24))) {
            throw new IllegalArgumentException(
                    "Entry time cannot be more than 24 hours in the past"
            );
        }

        if (!dto.getExpiryTime().isAfter(dto.getEntryTime())) {
            throw new IllegalArgumentException(
                    "Expiry time must be after entry time"
            );
        }
    }

    private void validatePriceRules(SignalRequestDTO dto) {

        if (dto.getDirection() == Direction.BUY) {

            if (dto.getStopLoss().compareTo(dto.getEntryPrice()) >= 0) {
                throw new IllegalArgumentException(
                        "BUY signal: Stop loss must be below entry price"
                );
            }

            if (dto.getTargetPrice().compareTo(dto.getEntryPrice()) <= 0) {
                throw new IllegalArgumentException(
                        "BUY signal: Target price must be above entry price"
                );
            }

        } else {

            if (dto.getStopLoss().compareTo(dto.getEntryPrice()) <= 0) {
                throw new IllegalArgumentException(
                        "SELL signal: Stop loss must be above entry price"
                );
            }

            if (dto.getTargetPrice().compareTo(dto.getEntryPrice()) >= 0) {
                throw new IllegalArgumentException(
                        "SELL signal: Target price must be below entry price"
                );
            }
        }
    }




}
