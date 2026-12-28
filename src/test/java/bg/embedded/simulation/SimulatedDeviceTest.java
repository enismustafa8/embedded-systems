package bg.embedded.simulation;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SimulatedDeviceTest {

    private SimulatedDevice simulatedDevice;

    @BeforeEach
    public void setup(){
        simulatedDevice = new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL);
    }
    
    @Test
    public void shouldCreateDevice(){
        assertEquals("esp32_01", simulatedDevice.getIndividualName());
        assertEquals("ESP32-01", simulatedDevice.getDeviceId());
        assertEquals(85.0, simulatedDevice.getBatteryPercent());
        assertEquals(25.0, simulatedDevice.getCpuLoad());
        assertEquals(180, simulatedDevice.getFreeMemory());
        assertEquals(OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), simulatedDevice.getLastHeartbeat());
        assertEquals(DeviceState.OPERATIONAL, simulatedDevice.getState());
    }

    @Test
    public void shouldUpdateDevice(){
        simulatedDevice.setBatteryPercent(45.0);
        simulatedDevice.setCpuLoad(90.0);
        simulatedDevice.setFreeMemory(100);
        simulatedDevice.setLastHeartbeat(OffsetDateTime.parse("2026-12-27T12:05:00+02:00"));
        simulatedDevice.setState(DeviceState.OVERLOADED);

        assertEquals(45.0, simulatedDevice.getBatteryPercent());
        assertEquals(90.0, simulatedDevice.getCpuLoad());
        assertEquals(100, simulatedDevice.getFreeMemory());
        assertEquals(OffsetDateTime.parse("2026-12-27T12:05:00+02:00"), simulatedDevice.getLastHeartbeat());
        assertEquals(DeviceState.OVERLOADED, simulatedDevice.getState());
    }

    @Test
    public void shouldAcceptBoundaryValues(){

        simulatedDevice.setBatteryPercent(0.0);
        assertEquals(0.0, simulatedDevice.getBatteryPercent());

        simulatedDevice.setBatteryPercent(100.0);
        assertEquals(100.0, simulatedDevice.getBatteryPercent());
    
        simulatedDevice.setCpuLoad(0.0);
        assertEquals(0.0, simulatedDevice.getCpuLoad());

        simulatedDevice.setCpuLoad(100.0);
        assertEquals(100.0, simulatedDevice.getCpuLoad());
        
        simulatedDevice.setFreeMemory(0);
        assertEquals(0, simulatedDevice.getFreeMemory());
    }

    @Test
    public void shouldRejectInvalidBatteryPercent(){
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setBatteryPercent(-1.0));
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setBatteryPercent(101.0));
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setBatteryPercent(Double.NaN));
        assertEquals(85.0, simulatedDevice.getBatteryPercent());
    }

    @Test
    public void shouldRejectInvalidCpuLoad(){
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setCpuLoad(-1.0));
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setCpuLoad(101.0));
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setCpuLoad(Double.NaN));
        assertEquals(25.0, simulatedDevice.getCpuLoad());
    }

    @Test
    public void shouldRejectInvalidFreeMemory(){
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setFreeMemory(-1));
        assertEquals(180, simulatedDevice.getFreeMemory());
    }

    @Test
    public void shouldRejectNullHeartbeat(){
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setLastHeartbeat(null));
        assertEquals(OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), simulatedDevice.getLastHeartbeat());
    }

    @Test
    public void shouldRejectNullState(){
        assertThrows(IllegalArgumentException.class, () -> simulatedDevice.setState(null));
        assertEquals(DeviceState.OPERATIONAL, simulatedDevice.getState());
    }

    @Test
    public void shouldRejectInvalidIndividualName(){
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice(null, "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("", "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice(" ", "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
    }

    @Test
    public void shouldRejectInvalidDeviceId(){
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", null, 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", " ", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
    }

    @Test
    public void shouldRejectInvalidInitialValues(){
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "ESP32-01", -1.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 101.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 25.0, -1, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 25.0, 180, null, DeviceState.OPERATIONAL));
        assertThrows(IllegalArgumentException.class, () -> new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), null));
    }

    @Test
    public void shouldKeepDevicesIndependent(){
        SimulatedDevice simulatedDevice1 = new SimulatedDevice("esp32_01", "ESP32-01", 85.0, 25.0, 180, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL);
        SimulatedDevice simulatedDevice2 = new SimulatedDevice("esp32_02", "ESP32-02", 70.0, 35.0, 150, OffsetDateTime.parse("2026-12-27T12:00:00+02:00"), DeviceState.OPERATIONAL);
        
        simulatedDevice1.setBatteryPercent(10.0);
        simulatedDevice1.setCpuLoad(95.0);
        simulatedDevice1.setState(DeviceState.FAILED);

        assertEquals(10.0, simulatedDevice1.getBatteryPercent());
        assertEquals(95, simulatedDevice1.getCpuLoad());
        assertEquals(DeviceState.FAILED, simulatedDevice1.getState());

        assertEquals(70.0, simulatedDevice2.getBatteryPercent());
        assertEquals(35, simulatedDevice2.getCpuLoad());
        assertEquals(DeviceState.OPERATIONAL, simulatedDevice2.getState());
    }
}
