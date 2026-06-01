package com.selfmade.nexus.iot.kafka;

import com.selfmade.nexus.iot.model.SensorReading;
import com.selfmade.nexus.iot.service.IotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for sensor readings published by IoT devices (via MQTT bridge or HTTP).
 *
 * <p>In a real IoT setup, devices publish to an MQTT broker (Mosquitto/HiveMQ).
 * A Kafka–MQTT bridge (e.g. Confluent MQTT Proxy or AWS IoT Core) forwards messages
 * to the {@code nexus.iot.readings} topic. This consumer processes them reactively.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SensorKafkaConsumer {

    private final IotService iotService;

    @KafkaListener(
            topics = "nexus.iot.readings",
            groupId = "nexus-iot-group"
    )
    public void onSensorReading(SensorReading reading) {
        log.debug("Received sensor reading from device={} type={} value={}",
                reading.getDeviceId(), reading.getType(), reading.getValue());

        // save() is reactive — subscribe() to trigger execution
        iotService.save(reading)
                .doOnError(e -> log.error("Failed to persist reading from {}: {}", reading.getDeviceId(), e.getMessage()))
                .subscribe();
    }
}
