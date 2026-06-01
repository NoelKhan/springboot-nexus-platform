package com.selfmade.nexus.iot.repository;

import com.selfmade.nexus.iot.model.SensorReading;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/** R2DBC reactive repository — all methods return Mono/Flux, never block. */
public interface SensorReadingRepository extends ReactiveCrudRepository<SensorReading, UUID> {

    Mono<SensorReading> findTopByDeviceIdOrderByRecordedAtDesc(String deviceId);

    Flux<SensorReading> findByLocationOrderByRecordedAtDesc(String location);

    /** Native SQL for distinct latest reading per device (R2DBC @Query) */
    @Query("""
            SELECT DISTINCT ON (device_id) *
            FROM sensor_readings
            ORDER BY device_id, recorded_at DESC
            """)
    Flux<SensorReading> findLatestPerDevice();
}
