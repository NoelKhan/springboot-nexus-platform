package com.selfmade.nexus.iot.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * R2DBC entity — note @Table from spring-data-relational, NOT @Entity from JPA.
 *
 * <p>Why R2DBC here?
 * <ul>
 *   <li>IoT generates thousands of readings per minute — blocking JDBC would exhaust thread pools</li>
 *   <li>R2DBC allows the service to handle high ingestion with a small number of threads</li>
 *   <li>Reactive back-pressure means the DB can signal the service to slow down gracefully</li>
 *   <li>SSE streaming to dashboards pairs naturally with Flux<SensorReading></li>
 * </ul>
 */
@Table("sensor_readings")
@Data
public class SensorReading {

    @Id
    private UUID id;

    private String deviceId;

    private String location;

    private SensorType type;

    private double value;

    private String unit;

    /** ISO-8601 timestamp from the device (preserve original, not server receive time) */
    private Instant recordedAt;

    /** Server ingestion time — used for lag monitoring */
    private Instant ingestedAt = Instant.now();

    public enum SensorType {
        TEMPERATURE,
        HUMIDITY,
        CO2_PPM,
        LIGHT_LUX,
        MOTION,
        NOISE_DB,
        AIR_QUALITY_AQI
    }
}
