package bg.embedded.simulation;

public class DeviceNotFoundException extends IllegalArgumentException {

    public DeviceNotFoundException(String deviceId) {
        super("Device not found: " + deviceId);
    }
}