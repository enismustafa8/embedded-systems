package bg.embedded.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import bg.embedded.ontology.OntologyService;

public final class SimulatedTaskLoader {

    private final OntologyService ontologyService;

    public SimulatedTaskLoader(OntologyService ontologyService) {
        if (ontologyService == null) {
            throw new IllegalArgumentException(
                "Ontology service cannot be null"
            );
        }

        this.ontologyService = ontologyService;
    }

    public List<SimulatedTask> loadTasks() {

        Set<OWLNamedIndividual> taskIndividuals =
            ontologyService.getIndividualsByClass("Task");

        List<SimulatedTask> tasks = new ArrayList<>();

        for (OWLNamedIndividual individual : taskIndividuals) {

            String individualName =
                individual.getIRI().getShortForm();

            String taskId =
                getRequiredDataValue(individualName, "hasTaskID");

            int priority = Integer.parseInt(
                getRequiredDataValue(individualName, "hasPriority")
            );

            int executionTime = Integer.parseInt(
                getRequiredDataValue(individualName, "hasExecutionTime")
            );

            Integer measurementInterval =
                getMeasurementInterval(individualName);

            String assignedDeviceId =
                getAssignedDeviceId(individualName);

            String stateName =
                getRequiredObjectValue(individualName, "hasTaskState");

            TaskState state = TaskState.valueOf(
                stateName.toUpperCase(Locale.ROOT)
            );

            tasks.add(new SimulatedTask(
                individualName,
                taskId,
                priority,
                executionTime,
                measurementInterval,
                assignedDeviceId,
                state
            ));
        }

        return tasks;
    }

    private String getRequiredDataValue(
        String individualName, String propertyName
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

        return values.iterator().next().getLiteral();
    }

    private String getRequiredObjectValue(
        String individualName, String propertyName
    ) {
        Set<OWLNamedIndividual> values =
            ontologyService.getObjectPropertyValues(
                individualName, propertyName
            );

        if (values.size() != 1) {
            throw new IllegalStateException(
                "Expected exactly one value for "
                + individualName + ": " + propertyName
            );
        }

        return values.iterator().next().getIRI().getShortForm();
    }

    private Integer getMeasurementInterval(String individualName) {

        Set<OWLLiteral> values =
            ontologyService.getDataPropertyValues(
                individualName, "hasMeasurementInterval"
            );

        if (values.isEmpty()) {
            return null;
        }

        if (values.size() != 1) {
            throw new IllegalStateException(
                "Multiple measurement intervals for " + individualName
            );
        }

        return Integer.parseInt(
            values.iterator().next().getLiteral()
        );
    }

    private String getAssignedDeviceId(String individualName) {

        Set<OWLNamedIndividual> devices =
            ontologyService.getObjectPropertyValues(
                individualName, "assignedTo"
            );

        if (devices.isEmpty()) {
            return null;
        }

        if (devices.size() != 1) {
            throw new IllegalStateException(
                "Multiple assigned devices for " + individualName
            );
        }

        String deviceIndividualName =
            devices.iterator().next().getIRI().getShortForm();

        return getRequiredDataValue(
            deviceIndividualName, "hasDeviceID"
        );
    }
}