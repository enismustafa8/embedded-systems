package bg.embedded;

import java.util.List;

import bg.embedded.ontology.OntologyService;
import bg.embedded.simulation.SimulatedSensor;
import bg.embedded.simulation.SimulatedSensorLoader;

public class App {

    public static void main(String[] args) {

        try (OntologyService ontologyService = new OntologyService()) {

            SimulatedSensorLoader loader =
                new SimulatedSensorLoader(ontologyService);

            List<SimulatedSensor> sensors = loader.loadSensors();

            System.out.println("Loaded sensors: " + sensors.size());

            for (SimulatedSensor sensor : sensors) {

                System.out.printf(
                    "%s | Device: %s | Type: %s | Value: %.2f | Time: %s%n",
                    sensor.getIndividualName(),
                    sensor.getDeviceId(),
                    sensor.getSensorType(),
                    sensor.getMeasurementValue(),
                    sensor.getLastMeasurementTime()
                );
            }
        }
    }
}