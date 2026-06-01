package com.selfmade.nexus.iot.service;

import com.selfmade.nexus.iot.model.SensorReading;
import com.selfmade.nexus.iot.repository.SensorReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Duration;

/**
 * Reactive IoT service.
 *
 * <p>Uses a {@link Sinks.Many} as an in-memory reactive hot stream.
 * When a new reading arrives (via HTTP or Kafka), it's saved to R2DBC and
 * simultaneously pushed to the sink. SSE subscribers receive it in real-time
 * without polling.
 *
 * <p>For production, replace the in-memory sink with a Redis Streams or Kafka
 * consumer to support multiple instances.
 */
@Service
@RequiredArgsConstructor
public class IotService {

    private final SensorReadingRepository repo;
    private final ReactiveRedisTemplate<String, SensorReading> redisTemplate;

    /** Hot multicasting sink — all SSE subscribers share the same event stream */
    private final Sinks.Many<SensorReading> readingSink =
            Sinks.many().multicast().onBackpressureBuffer();

    public Mono<SensorReading> save(SensorReading reading) {
        return repo.save(reading)
                .doOnSuccess(saved -> {
                    // Cache latest reading per device in Redis (1 min TTL)
                    redisTemplate.opsForValue()
                            .set("iot:latest:" + saved.getDeviceId(), saved, Duration.ofMinutes(1))
                            .subscribe();

                    // Push to reactive stream for SSE subscribers
                    readingSink.tryEmitNext(saved);
                });
    }

    public Mono<SensorReading> getLatestReading(String deviceId) {
        return redisTemplate.opsForValue()
                .get("iot:latest:" + deviceId)
                .switchIfEmpty(repo.findTopByDeviceIdOrderByRecordedAtDesc(deviceId));
    }

    public Flux<SensorReading> streamByLocation(String location) {
        return readingSink.asFlux()
                .filter(r -> location.equalsIgnoreCase(r.getLocation()));
    }

    public Flux<SensorReading> getLatestPerDevice() {
        return repo.findLatestPerDevice();
    }
}
