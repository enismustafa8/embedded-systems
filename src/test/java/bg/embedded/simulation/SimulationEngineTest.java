package bg.embedded.simulation;

import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimulationEngineTest {

    private SimulatedDevice device;
    private SimulationEngine engine;

    @BeforeEach
    void setup() {
        device = new SimulatedDevice(
            "esp32_01",
            "ESP32-01",
            85.0,
            25.0,
            180,
            OffsetDateTime.now().minusMinutes(1),
            DeviceState.OPERATIONAL
        );

        engine = new SimulationEngine(List.of(device));
    }

    @AfterEach
    void tearDown() {
        engine.close();
    }

    @Test
    void shouldDecreaseBatteryAfterTick() {
        engine.tick();

        assertEquals(84.9, device.getBatteryPercent(), 0.0001);
    }

    @Test
    void shouldUpdateHeartbeat() {
        OffsetDateTime previous = device.getLastHeartbeat();

        engine.tick();

        assertTrue(device.getLastHeartbeat().isAfter(previous));
    }

    @Test
    void shouldKeepResourcesWithinBounds() {
        device.setCpuLoad(100);
        device.setFreeMemory(0);

        for (int i = 0; i < 20; i++) {
            engine.tick();

            assertTrue(device.getCpuLoad() >= 0);
            assertTrue(device.getCpuLoad() <= 100);
            assertTrue(device.getFreeMemory() >= 0);
        }
    }

    @Test
    void shouldFailDevice() {
        engine.failDevice("ESP32-01");

        assertEquals(DeviceState.FAILED, device.getState());
    }

    @Test
    void shouldNotUpdateFailedDevice() {
        engine.failDevice("ESP32-01");

        OffsetDateTime heartbeat = device.getLastHeartbeat();

        engine.tick();

        assertEquals(85.0, device.getBatteryPercent());
        assertEquals(25.0, device.getCpuLoad());
        assertEquals(180, device.getFreeMemory());
        assertEquals(heartbeat, device.getLastHeartbeat());
    }

    @Test
    void shouldRecoverDevice() {
        engine.failDevice("ESP32-01");
        engine.recoverDevice("ESP32-01");

        assertEquals(DeviceState.OPERATIONAL, device.getState());
    }

    @Test
    void shouldFailDeviceWhenBatteryIsDepleted() {
        device.setBatteryPercent(0.05);

        engine.tick();

        assertEquals(0.0, device.getBatteryPercent());
        assertEquals(DeviceState.FAILED, device.getState());
    }

    @Test
    void shouldRejectRecoveryWithoutBattery() {
        device.setBatteryPercent(0);
        engine.failDevice("ESP32-01");

        assertThrows(
            IllegalStateException.class,
            () -> engine.recoverDevice("ESP32-01")
        );
    }

    @Test
    void shouldRejectUnknownDevice() {
        assertThrows(
            IllegalArgumentException.class,
            () -> engine.failDevice("ESP32-99")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> engine.recoverDevice("ESP32-99")
        );
    }

    @Test
    void shouldRejectInvalidDeviceList() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEngine(null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulationEngine(List.of())
        );
    }

    @Test
    void shouldReturnCorrectDeviceSnapshot() {
        List<DeviceSnapshot> snapshots = engine.getDeviceSnapshots();

        assertEquals(1, snapshots.size());

        DeviceSnapshot snapshot = snapshots.get(0);

        assertEquals(device.getIndividualName(), snapshot.individualName());
        assertEquals(device.getDeviceId(), snapshot.deviceId());
        assertEquals(device.getBatteryPercent(), snapshot.batteryPercent());
        assertEquals(device.getCpuLoad(), snapshot.cpuLoad());
        assertEquals(device.getFreeMemory(), snapshot.freeMemory());
        assertEquals(device.getLastHeartbeat(), snapshot.lastHeartbeat());
        assertEquals(device.getState(), snapshot.state());
    }

    @Test
    void shouldKeepSnapshotIndependent() {
        DeviceSnapshot snapshot = engine.getDeviceSnapshots().get(0);

        engine.tick();

        assertEquals(85.0, snapshot.batteryPercent());
        assertEquals(84.9, device.getBatteryPercent(), 0.0001);
    }
    @Test
    void shouldReturnUnmodifiableSnapshotList() {
        List<DeviceSnapshot> snapshots = engine.getDeviceSnapshots();

        assertThrows(UnsupportedOperationException.class, () -> snapshots.clear());
    }
    
}