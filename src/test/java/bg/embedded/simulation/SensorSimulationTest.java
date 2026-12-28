package bg.embedded.simulation;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import bg.embedded.ontology.OntologyService;

class SensorSimulationTest {

    @Test
    void shouldSimulateSensorsAndDeviceFailure() {

        try (OntologyService ontologyService = new OntologyService()) {

            List<SimulatedDevice> devices =
                new SimulatedDeviceLoader(ontologyService).loadDevices();

            List<SimulatedSensor> sensors =
                new SimulatedSensorLoader(ontologyService).loadSensors();

            assertEquals(5, devices.size());
            assertEquals(6, sensors.size());

            try (SimulationEngine engine =
                     new SimulationEngine(devices, sensors)) {

                List<SensorSnapshot> before =
                    engine.getSensorSnapshots();

                engine.tick();

                List<SensorSnapshot> after =
                    engine.getSensorSnapshots();

                assertEquals(6, after.size());

                for (int i = 0; i < before.size(); i++) {

                    assertTrue(
                        after.get(i).lastMeasurementTime()
                            .isAfter(before.get(i).lastMeasurementTime())
                    );
                }

                engine.failDevice("ESP32-01");

                SensorSnapshot failedBefore =
                    findTemperatureSensor(engine);

                engine.tick();

                SensorSnapshot failedAfter =
                    findTemperatureSensor(engine);

                assertEquals(failedBefore, failedAfter);

                engine.recoverDevice("ESP32-01");
                engine.tick();

                SensorSnapshot recovered =
                    findTemperatureSensor(engine);

                assertTrue(
                    recovered.lastMeasurementTime()
                        .isAfter(failedAfter.lastMeasurementTime())
                );
            }
        }
    }

    private SensorSnapshot findTemperatureSensor(
        SimulationEngine engine
    ) {
        return engine.getSensorSnapshots()
            .stream()
            .filter(sensor -> sensor.individualName()
                .equals("temperatureSensor_01"))
            .findFirst()
            .orElseThrow();
    }
}