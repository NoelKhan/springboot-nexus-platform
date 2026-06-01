package com.selfmade.nexus.iot.controller;

import com.selfmade.nexus.iot.model.SensorReading;
import com.selfmade.nexus.iot.service.IotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Reactive IoT REST controller.
 *
 * <p>Key differences from a standard {@code @RestController}:
 * <ul>
 *   <li>Returns {@code Flux<T>} or {@code Mono<T>} instead of {@code List<T>} or {@code T}</li>
 *   <li>{@code text/event-stream} endpoint streams live readings to dashboards via SSE</li>
 *   <li>No blocking calls anywhere — the entire chain is reactive</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/iot")
@RequiredArgsConstructor
public class IotController {

    private final IotService iotService;

    /**
     * Ingest a single reading via HTTP (for HTTP-capable devices).
     * MQTT devices publish to Kafka; that's consumed by {@link com.selfmade.nexus.iot.kafka.SensorKafkaConsumer}.
     */
    @PostMapping("/readings")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<SensorReading> ingestReading(@RequestBody SensorReading reading) {
        return iotService.save(reading);
    }

    /** Get the latest reading for a specific device */
    @GetMapping("/readings/{deviceId}/latest")
    public Mono<SensorReading> getLatest(@PathVariable String deviceId) {
        return iotService.getLatestReading(deviceId);
    }

    /**
     * Server-Sent Events stream — live sensor data pushed to the browser every second.
     *
     * <p>Frontend connects with:
     * {@code const source = new EventSource('/api/iot/stream/living-room');}
     */
    @GetMapping(value = "/stream/{location}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<SensorReading>> streamByLocation(@PathVariable String location) {
        return iotService.streamByLocation(location)
                .map(reading -> ServerSentEvent.<SensorReading>builder()
                        .id(reading.getId() != null ? reading.getId().toString() : "")
                        .event("sensor-reading")
                        .data(reading)
                        .build())
                .delayElements(Duration.ofSeconds(1));
    }

    /** Current snapshot of all active sensors for a dashboard overview */
    @GetMapping("/dashboard")
    public Flux<SensorReading> dashboard() {
        return iotService.getLatestPerDevice();
    }
}
