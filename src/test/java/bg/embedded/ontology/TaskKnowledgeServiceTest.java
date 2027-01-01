package bg.embedded.ontology;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class TaskKnowledgeServiceTest {

    @Test
    void shouldFindCompatibleTemperatureDevices() {
        try (OntologyService service = new OntologyService()) {

            TaskKnowledgeService knowledge =
                new TaskKnowledgeService(service);

            List<String> devices =
                knowledge.findCompatibleDevices("temperatureTask_01");

            assertEquals(2, devices.size());
            assertEquals(
                Set.of("esp32_01", "esp32_02"),
                Set.copyOf(devices)
            );
        }
    }

    @Test
    void shouldFindCompatibleHumidityDevices() {
        try (OntologyService service = new OntologyService()) {

            TaskKnowledgeService knowledge =
                new TaskKnowledgeService(service);

            List<String> devices =
                knowledge.findCompatibleDevices("humidityTask_01");

            assertEquals(2, devices.size());
            assertEquals(
                Set.of("esp32_02", "esp32_03"),
                Set.copyOf(devices)
            );
        }
    }

    @Test
    void shouldFindCompatibleProcessingDevices() {
        try (OntologyService service = new OntologyService()) {

            TaskKnowledgeService knowledge =
                new TaskKnowledgeService(service);

            List<String> devices =
                knowledge.findCompatibleDevices("processingTask_01");

            assertEquals(2, devices.size());
            assertEquals(
                Set.of("esp32_02", "esp32_05"),
                Set.copyOf(devices)
            );
        }
    }

    @Test
    void shouldLoadTemperatureResourceRequirements() {
        try (OntologyService service = new OntologyService()) {

            TaskKnowledgeService knowledge =
                new TaskKnowledgeService(service);

            List<ResourceRequirement> requirements =
                knowledge.getTaskRequirements("temperatureTask_01");

            assertEquals(1, requirements.size());

            ResourceRequirement requirement = requirements.get(0);

            assertEquals(
                "ComputationalResource",
                requirement.resourceType()
            );

            assertEquals(10.0, requirement.requiredAmount(), 0.001);
            assertEquals("%", requirement.unit());
        }
    }

    @Test
    void shouldLoadCommunicationResourceRequirements() {
        try (OntologyService service = new OntologyService()) {

            TaskKnowledgeService knowledge =
                new TaskKnowledgeService(service);

            List<ResourceRequirement> requirements =
                knowledge.getTaskRequirements("communicationTask_01");

            assertEquals(1, requirements.size());

            ResourceRequirement requirement = requirements.get(0);

            assertEquals(
                "CommunicationResource",
                requirement.resourceType()
            );

            assertEquals(2.0, requirement.requiredAmount(), 0.001);
            assertEquals("Mbps", requirement.unit());
        }
    }

    @Test
    void shouldRejectNullOntologyService() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new TaskKnowledgeService(null)
        );
    }
}