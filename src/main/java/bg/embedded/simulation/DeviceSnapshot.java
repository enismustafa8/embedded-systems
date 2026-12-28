package bg.embedded.simulation;

import java.time.OffsetDateTime;

public record DeviceSnapshot(String individualName, String deviceId, double batteryPercent, double cpuLoad, int freeMemory, OffsetDateTime lastHeartbeat, DeviceState state) {
}
