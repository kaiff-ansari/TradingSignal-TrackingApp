package com.trading.trackingSignalApp.repository;

import com.trading.trackingSignalApp.entity.Signal;
import com.trading.trackingSignalApp.enums.SignalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SignalRepository extends JpaRepository<Signal, Long> {

    List<Signal> findByStatus(SignalStatus status);
}
