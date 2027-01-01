package bg.embedded.ontology;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

public final class TaskKnowledgeService {

    private final OntologyService ontologyService;

    public TaskKnowledgeService(OntologyService ontologyService) {
        if (ontologyService == null) {
            throw new IllegalArgumentException(
                "Ontology service cannot be null"
            );
        }

        this.ontologyService = ontologyService;
    }

    public List<String> findCompatibleDevices(
            String taskIndividualName) {

        Set<OWLNamedIndividual> requiredCapabilities =
            ontologyService.getObjectPropertyValues(
                taskIndividualName, "requiresCapability"
            );

        Set<OWLNamedIndividual> requiredZones =
            ontologyService.getObjectPropertyValues(
                taskIndividualName, "requiresMonitoringZone"
            );

        Set<OWLNamedIndividual> devices =
            ontologyService.getIndividualsByClass("EmbeddedSystem");

        List<String> compatibleDevices = new ArrayList<>();

        for (OWLNamedIndividual device : devices) {

            String deviceName = device.getIRI().getShortForm();

            Set<OWLNamedIndividual> capabilities =
                ontologyService.getObjectPropertyValues(
                    deviceName, "hasCapability"
                );

            Set<OWLNamedIndividual> zones =
                ontologyService.getObjectPropertyValues(
                    deviceName, "locatedIn"
                );

            if (capabilities.containsAll(requiredCapabilities)
                    && zones.containsAll(requiredZones)) {

                compatibleDevices.add(deviceName);
            }
        }

        return List.copyOf(compatibleDevices);
    }

    public List<ResourceRequirement> getTaskRequirements(
        String taskIndividualName) {

    Set<OWLNamedIndividual> resources =
        ontologyService.getObjectPropertyValues(
            taskIndividualName, "requiresResource"
        );

    List<ResourceRequirement> requirements = new ArrayList<>();

    for (OWLNamedIndividual resource : resources) {

        String resourceName = resource.getIRI().getShortForm();

        String resourceType = getResourceType(resource);

        double requiredAmount = Double.parseDouble(
            getRequiredDataValue(resourceName, "hasRequiredAmount")
        );

        String unit = getRequiredDataValue(
            resourceName, "hasUnit"
        );

        requirements.add(new ResourceRequirement(
            resourceType,
            requiredAmount,
            unit
        ));
    }

    return List.copyOf(requirements);
}

private String getResourceType(OWLNamedIndividual resource) {

    List<String> resourceTypes = List.of(
        "ComputationalResource",
        "CommunicationResource",
        "MemoryResource",
        "EnergyResource"
    );

    for (String type : resourceTypes) {
        if (ontologyService.getIndividualsByClass(type)
                .contains(resource)) {
            return type;
        }
    }

    throw new IllegalStateException(
        "Unknown resource type: " + resource
    );
}

    private String getRequiredDataValue(
        String individualName, String propertyName) {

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
}