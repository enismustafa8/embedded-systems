package bg.embedded.simulation;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import bg.embedded.ontology.OntologyService;

public class SimulatedSensorLoader {

    private final OntologyService ontologyService;

    public SimulatedSensorLoader(OntologyService ontologyService) {
        if (ontologyService == null) {
            throw new IllegalArgumentException(
                "OntologyService cannot be null"
            );
        }

        this.ontologyService = ontologyService;
    }

    public List<SimulatedSensor> loadSensors() {

        List<SimulatedSensor> sensors = new ArrayList<>();

        Set<OWLNamedIndividual> devices =
            ontologyService.getIndividualsByClass("EmbeddedSystem");

        Set<OWLNamedIndividual> temperatureSensors =
            ontologyService.getIndividualsByClass("TemperatureSensor");

        Set<OWLNamedIndividual> humiditySensors =
            ontologyService.getIndividualsByClass("HumiditySensor");

        Set<OWLNamedIndividual> lightSensors =
            ontologyService.getIndividualsByClass("LightSensor");

        for (OWLNamedIndividual device : devices) {

            String deviceName = device.getIRI().getShortForm();

            String deviceId = getRequiredDataValue(
                deviceName, "hasDeviceID"
            ).getLiteral();

            Set<OWLNamedIndividual> deviceSensors =
                ontologyService.getObjectPropertyValues(
                    deviceName, "hasSensor"
                );

            for (OWLNamedIndividual sensor : deviceSensors) {

                String sensorName = sensor.getIRI().getShortForm();

                SensorType type;

                if (temperatureSensors.contains(sensor)) {
                    type = SensorType.TEMPERATURE;

                } else if (humiditySensors.contains(sensor)) {
                    type = SensorType.HUMIDITY;

                } else if (lightSensors.contains(sensor)) {
                    type = SensorType.LIGHT;

                } else {
                    throw new IllegalStateException(
                        "Unsupported sensor type: " + sensorName
                    );
                }

                double measurementValue = getRequiredDataValue(
                    sensorName, "hasMeasurementValue"
                ).parseDouble();

                OffsetDateTime lastMeasurementTime =
                    OffsetDateTime.parse(
                        getRequiredDataValue(
                            sensorName, "hasLastMeasurementTime"
                        ).getLiteral()
                    );

                SimulatedSensor simulatedSensor = new SimulatedSensor(
                    sensorName,
                    deviceId,
                    type,
                    measurementValue,
                    lastMeasurementTime
                );

                sensors.add(simulatedSensor);
            }
        }

        return sensors;
    }

    private OWLLiteral getRequiredDataValue(
        String individualName,
        String propertyName
    ) {
        Set<OWLLiteral> values =
            ontologyService.getDataPropertyValues(
                individualName, propertyName
            );

        if (values.size() != 1) {
            throw new IllegalStateException(
                "Expected exactly one value for "
                + individualName + ": " + propertyName
            );
        }

        return values.iterator().next();
    }
}