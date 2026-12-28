package bg.embedded.simulation;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.embedded.ontology.OntologyService;

public class SimulatedDeviceLoaderTest {

    private OntologyService ontologyService;
    private SimulatedDeviceLoader loader;

    @BeforeEach
    public void setup() {
        ontologyService = new OntologyService();
        loader = new SimulatedDeviceLoader(ontologyService);
    }

    @AfterEach
    public void tearDown() {
        ontologyService.close();
    }

    @Test
    public void shouldLoadAllDevices() {
        List<SimulatedDevice> devices = loader.loadDevices();

        assertEquals(5, devices.size());
    }

    @Test
    public void shouldLoadCorrectDeviceIds() {
        List<SimulatedDevice> devices = loader.loadDevices();

        Set<String> deviceIds = devices.stream()
            .map(SimulatedDevice::getDeviceId)
            .collect(Collectors.toSet());

        assertEquals(
            Set.of(
                "ESP32-01",
                "ESP32-02",
                "ESP32-03",
                "ESP32-04",
                "ESP32-05"
            ),
            deviceIds
        );
    }

    @Test
    public void shouldLoadCorrectDeviceValues() {
        List<SimulatedDevice> devices = loader.loadDevices();

        SimulatedDevice device = devices.stream()
            .filter(d -> d.getDeviceId().equals("ESP32-01"))
            .findFirst()
            .orElseThrow();

        assertEquals("esp32_01", device.getIndividualName());
        assertEquals(85.0, device.getBatteryPercent());
        assertEquals(25.0, device.getCpuLoad());
        assertEquals(180, device.getFreeMemory());
        assertEquals(DeviceState.OPERATIONAL, device.getState());

        assertEquals(
            OffsetDateTime.parse("2026-12-17T20:00:00+02:00").toInstant(),
            device.getLastHeartbeat().toInstant()
        );
    }

    @Test
    public void shouldNotModifyOntology() {
        int initialAxiomCount = ontologyService.getAxiomCount();

        loader.loadDevices();

        assertEquals(initialAxiomCount, ontologyService.getAxiomCount());
        assertTrue(ontologyService.isConsistent());
    }

    @Test
    public void shouldRejectNullOntologyService() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulatedDeviceLoader(null)
        );
    }
}