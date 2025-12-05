package Proyect.IoTParkers.dashboard.domain.model.valueobjects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Sensor Data Value Object
 * Dynamic structure to hold different types of sensor readings
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SensorData {
    private Map<String, Object> data = new HashMap<>();
    private Instant timestamp;

    public SensorData(Instant timestamp) {
        this.data = new HashMap<>();
        this.timestamp = timestamp;
    }

    public void addData(String key, Object value) {
        this.data.put(key, value);
    }

    public Object getData(String key) {
        return this.data.get(key);
    }
}
