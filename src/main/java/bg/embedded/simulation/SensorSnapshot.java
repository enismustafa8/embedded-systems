package bg.embedded.simulation;

import java.time.OffsetDateTime;

public record SensorSnapshot(
    String individualName,
    String deviceId,
    SensorType type,
    double measurementValue,
    OffsetDateTime lastMeasurementTime
) {}