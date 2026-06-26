package com.trading.trackingSignalApp.services;



import com.trading.trackingSignalApp.client.BinanceClient;
import com.trading.trackingSignalApp.dto.SignalRequestDTO;
import com.trading.trackingSignalApp.dto.SignalResponseDTO;
import com.trading.trackingSignalApp.entity.Signal;
import com.trading.trackingSignalApp.enums.Direction;
import com.trading.trackingSignalApp.enums.SignalStatus;
import com.trading.trackingSignalApp.repository.SignalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SignalServiceTest {

    @Mock
    private SignalRepository signalRepository;

    @Mock
    private BinanceClient binanceClient;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private SignalService signalService;



    private SignalRequestDTO buyRequest;
    private SignalRequestDTO sellRequest;
    private Signal buySignal;
    private Signal sellSignal;

    @BeforeEach
    void setUp() {


        buyRequest = new SignalRequestDTO();
        buyRequest.setSymbol("BTCUSDT");
        buyRequest.setDirection(Direction.BUY);
        buyRequest.setEntryPrice(new BigDecimal("100"));
        buyRequest.setStopLoss(new BigDecimal("90"));
        buyRequest.setTargetPrice(new BigDecimal("120"));
        buyRequest.setEntryTime(LocalDateTime.now());
        buyRequest.setExpiryTime(LocalDateTime.now().plusHours(5));


        sellRequest = new SignalRequestDTO();
        sellRequest.setSymbol("ETHUSDT");
        sellRequest.setDirection(Direction.SELL);
        sellRequest.setEntryPrice(new BigDecimal("100"));
        sellRequest.setStopLoss(new BigDecimal("110"));        sellRequest.setTargetPrice(new BigDecimal("80"));
        sellRequest.setEntryTime(LocalDateTime.now());
        sellRequest.setExpiryTime(LocalDateTime.now().plusHours(5));


        buySignal = new Signal();
        buySignal.setId(1L);
        buySignal.setSymbol("BTCUSDT");
        buySignal.setDirection(Direction.BUY);
        buySignal.setEntryPrice(new BigDecimal("100"));
        buySignal.setStopLoss(new BigDecimal("90"));
        buySignal.setTargetPrice(new BigDecimal("120"));
        buySignal.setStatus(SignalStatus.OPEN);
        buySignal.setEntryTime(LocalDateTime.now());
        buySignal.setExpiryTime(LocalDateTime.now().plusHours(5));

        // SELL Signal entity
        sellSignal = new Signal();
        sellSignal.setId(2L);
        sellSignal.setSymbol("ETHUSDT");
        sellSignal.setDirection(Direction.SELL);
        sellSignal.setEntryPrice(new BigDecimal("100"));
        sellSignal.setStopLoss(new BigDecimal("110"));
        sellSignal.setTargetPrice(new BigDecimal("80"));
        sellSignal.setStatus(SignalStatus.OPEN);
        sellSignal.setEntryTime(LocalDateTime.now());
        sellSignal.setExpiryTime(LocalDateTime.now().plusHours(5));
    }



    @Test
    void createSignal_BUY_validRequest_shouldSaveSuccessfully() {

        Signal savedSignal = buySignal;
        SignalResponseDTO responseDTO = new SignalResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setStatus(SignalStatus.OPEN);

        when(modelMapper.map(buyRequest, Signal.class)).thenReturn(savedSignal);
        when(signalRepository.save(any(Signal.class))).thenReturn(savedSignal);
        when(modelMapper.map(savedSignal, SignalResponseDTO.class)).thenReturn(responseDTO);

        SignalResponseDTO result = signalService.createSignal(buyRequest);

        assertNotNull(result);
        assertEquals(SignalStatus.OPEN, result.getStatus());
        verify(signalRepository, times(1)).save(any(Signal.class));
    }

    @Test
    void createSignal_SELL_validRequest_shouldSaveSuccessfully() {

        Signal savedSignal = sellSignal;
        SignalResponseDTO responseDTO = new SignalResponseDTO();
        responseDTO.setId(2L);
        responseDTO.setStatus(SignalStatus.OPEN);

        when(modelMapper.map(sellRequest, Signal.class)).thenReturn(savedSignal);
        when(signalRepository.save(any(Signal.class))).thenReturn(savedSignal);
        when(modelMapper.map(savedSignal, SignalResponseDTO.class)).thenReturn(responseDTO);

        SignalResponseDTO result = signalService.createSignal(sellRequest);

        assertNotNull(result);
        assertEquals(SignalStatus.OPEN, result.getStatus());
        verify(signalRepository, times(1)).save(any(Signal.class));
    }



    @Test
    void createSignal_BUY_stopLossAboveEntryPrice_shouldThrowException() {

        buyRequest.setStopLoss(new BigDecimal("110"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(buyRequest)
        );

        assertEquals("BUY signal: Stop loss must be below entry price", exception.getMessage());
    }

    @Test
    void createSignal_BUY_targetPriceBelowEntryPrice_shouldThrowException() {

        buyRequest.setTargetPrice(new BigDecimal("90"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(buyRequest)
        );

        assertEquals("BUY signal: Target price must be above entry price", exception.getMessage());
    }



    @Test
    void createSignal_SELL_stopLossBelowEntryPrice_shouldThrowException() {

        sellRequest.setStopLoss(new BigDecimal("90")); // ❌ below entry price

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(sellRequest)
        );

        assertEquals("SELL signal: Stop loss must be above entry price", exception.getMessage());
    }

    @Test
    void createSignal_SELL_targetPriceAboveEntryPrice_shouldThrowException() {

        sellRequest.setTargetPrice(new BigDecimal("120"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(sellRequest)
        );

        assertEquals("SELL signal: Target price must be below entry price", exception.getMessage());
    }



    @Test
    void createSignal_entryTimeMoreThan24HoursInPast_shouldThrowException() {

        buyRequest.setEntryTime(LocalDateTime.now().minusHours(25));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(buyRequest)
        );

        assertEquals("Entry time cannot be more than 24 hours in the past", exception.getMessage());
    }

    @Test
    void createSignal_expiryTimeBeforeEntryTime_shouldThrowException() {

        buyRequest.setExpiryTime(LocalDateTime.now().minusHours(1));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> signalService.createSignal(buyRequest)
        );

        assertEquals("Expiry time must be after entry time", exception.getMessage());
    }

    @Test
    void createSignal_entryTimeWithin24Hours_shouldPass() {


        buyRequest.setEntryTime(LocalDateTime.now().minusHours(23));
        buyRequest.setExpiryTime(LocalDateTime.now().plusHours(5));

        Signal savedSignal = buySignal;
        SignalResponseDTO responseDTO = new SignalResponseDTO();

        when(modelMapper.map(buyRequest, Signal.class)).thenReturn(savedSignal);
        when(signalRepository.save(any())).thenReturn(savedSignal);
        when(modelMapper.map(savedSignal, SignalResponseDTO.class)).thenReturn(responseDTO);

        assertDoesNotThrow(() -> signalService.createSignal(buyRequest));
    }



    @Test
    void getSignalById_BUY_priceAboveTarget_shouldBeTargetHit() {


        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("130"));
        when(signalRepository.save(any())).thenReturn(buySignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(1L);

        assertEquals(SignalStatus.TARGET_HIT, buySignal.getStatus());
        verify(signalRepository, times(1)).save(buySignal);
    }

    @Test
    void getSignalById_BUY_priceBelowStopLoss_shouldBeStopLossHit() {


        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("85"));
        when(signalRepository.save(any())).thenReturn(buySignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(1L);

        assertEquals(SignalStatus.STOPLOSS_HIT, buySignal.getStatus());
    }

    @Test
    void getSignalById_SELL_priceBelowTarget_shouldBeTargetHit() {


        when(signalRepository.findById(2L)).thenReturn(Optional.of(sellSignal));
        when(binanceClient.getCurrentPrice("ETHUSDT")).thenReturn(new BigDecimal("70"));
        when(signalRepository.save(any())).thenReturn(sellSignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(2L);

        assertEquals(SignalStatus.TARGET_HIT, sellSignal.getStatus());
    }

    @Test
    void getSignalById_SELL_priceAboveStopLoss_shouldBeStopLossHit() {


        when(signalRepository.findById(2L)).thenReturn(Optional.of(sellSignal));
        when(binanceClient.getCurrentPrice("ETHUSDT")).thenReturn(new BigDecimal("115"));
        when(signalRepository.save(any())).thenReturn(sellSignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(2L);

        assertEquals(SignalStatus.STOPLOSS_HIT, sellSignal.getStatus());
    }

    @Test
    void getSignalById_expiredSignal_shouldBeExpired() {


        buySignal.setExpiryTime(LocalDateTime.now().minusHours(1));

        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));
        when(signalRepository.save(any())).thenReturn(buySignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(1L);

        assertEquals(SignalStatus.EXPIRED, buySignal.getStatus());

        verify(binanceClient, never()).getCurrentPrice(any());
    }

    @Test
    void getSignalById_alreadyTargetHit_shouldNotEvaluateAgain() {


        buySignal.setStatus(SignalStatus.TARGET_HIT);

        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(1L);


        verify(binanceClient, never()).getCurrentPrice(any());
        verify(signalRepository, never()).save(any());
    }



    @Test
    void roi_BUY_targetHit_shouldCalculateCorrectly() {


        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("130"));
        when(signalRepository.save(any())).thenReturn(buySignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(1L);

        assertEquals(new BigDecimal("30.00"), buySignal.getRealizedRoi());
    }

    @Test
    void roi_SELL_targetHit_shouldCalculateCorrectly() {


        when(signalRepository.findById(2L)).thenReturn(Optional.of(sellSignal));
        when(binanceClient.getCurrentPrice("ETHUSDT")).thenReturn(new BigDecimal("70"));
        when(signalRepository.save(any())).thenReturn(sellSignal);
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        signalService.getSignalById(2L);

        assertEquals(new BigDecimal("30.00"), sellSignal.getRealizedRoi());
    }



    @Test
    void deleteSignal_validId_shouldDeleteSuccessfully() {

        when(signalRepository.findById(1L)).thenReturn(Optional.of(buySignal));

        signalService.deleteSignal(1L);

        verify(signalRepository, times(1)).delete(buySignal);
    }

    @Test
    void deleteSignal_invalidId_shouldThrowException() {

        when(signalRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> signalService.deleteSignal(99L)
        );

        assertEquals("Signal not found with id: 99", exception.getMessage());
    }



    @Test
    void getAllSignals_shouldReturnAllSignals() {

        when(signalRepository.findAll()).thenReturn(List.of(buySignal, sellSignal));
        when(binanceClient.getCurrentPrice(any())).thenReturn(new BigDecimal("105"));
        when(modelMapper.map(any(Signal.class), eq(SignalResponseDTO.class)))
                .thenReturn(new SignalResponseDTO());

        List<SignalResponseDTO> result = signalService.getAllSignals();

        assertNotNull(result);
        assertEquals(2, result.size());
    }
}
