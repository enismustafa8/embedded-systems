
package bg.embedded.ontology;

import java.time.OffsetDateTime;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.vocab.OWL2Datatype;

public class OntologyServiceTest {
    
    private OntologyService ontologyService;

    @BeforeEach
    public void setup(){
        ontologyService = new OntologyService();
    }

    @AfterEach
    public void tearDown(){
        ontologyService.close();
    }
    
    @Test
    public void shouldLoadOntology(){
        int count = ontologyService.getAxiomCount();
        assertEquals(1092, count);
    }

    @Test
    public void shouldBeConsistent(){
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldRetrieveAllDevices(){
        Set<OWLNamedIndividual> collection = ontologyService.getIndividualsByClass("EmbeddedSystem");
        int size = collection.size();
        assertEquals(5, size);
    }

    @Test
    public void shouldRetrieveDeviceState(){
        Set<OWLNamedIndividual> individual = ontologyService.getObjectPropertyValues("esp32_01", "hasDeviceState");
        int size = individual.size();
        assertEquals(1, size);
        OWLNamedIndividual state = individual.iterator().next();
        String stateName = state.getIRI().getShortForm();
        assertEquals("operational", stateName);
    }

    @Test
    public void shouldRetrieveDeviceCpuLoad(){
        Set<OWLLiteral> values = ontologyService.getDataPropertyValues("esp32_01", "hasCPULoad");
        int size = values.size();
        assertEquals(1, size);
        OWLLiteral literal = values.iterator().next();
        double cpuLoad = literal.parseDouble();
        assertEquals(25.0, cpuLoad, 0.0001);
    }
    
    @Test
    public void shouldUpdateDeviceState(){
        ontologyService.updateObjectProperty("esp32_01", "hasDeviceState", "failed");
        Set<OWLNamedIndividual> deviceState = ontologyService.getObjectPropertyValues("esp32_01", "hasDeviceState");
        int size = deviceState.size();
        assertEquals(1, size);
        OWLNamedIndividual updateState = deviceState.iterator().next();
        String state = updateState.getIRI().getShortForm();
        assertEquals("failed", state);
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldUpdateDeviceCpuLoad(){
        ontologyService.updateDataProperty("esp32_01", "hasCPULoad", 85.0);
        Set<OWLLiteral> load = ontologyService.getDataPropertyValues("esp32_01", "hasCPULoad");
        int size = load.size();
        assertEquals(1, size);
        OWLLiteral cpuLoad = load.iterator().next();
        double percent = cpuLoad.parseDouble();
        assertEquals(85.0, percent, 0.0001);
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldUpdateDeviceId(){
        ontologyService.updateDataProperty("esp32_01", "hasDeviceID", "ESP32-101");
        Set<OWLLiteral> id = ontologyService.getDataPropertyValues("esp32_01", "hasDeviceID");
        int size = id.size();
        assertEquals(1, size);
        OWLLiteral deviceId = id.iterator().next();
        String updatedId = deviceId.getLiteral();
        assertEquals("ESP32-101", updatedId);
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldUpdateDeviceFreeMemory(){
        ontologyService.updateDataProperty("esp32_01", "hasFreeMemory", 150, OWL2Datatype.XSD_NON_NEGATIVE_INTEGER);
        Set<OWLLiteral> memoryValues = ontologyService.getDataPropertyValues("esp32_01", "hasFreeMemory");
        int size = memoryValues.size();
        assertEquals(1, size);
        OWLLiteral literal = memoryValues.iterator().next();
        int updatedMemory = literal.parseInteger();
        assertEquals(150, updatedMemory);
        assertEquals(OWL2Datatype.XSD_NON_NEGATIVE_INTEGER.getIRI(), literal.getDatatype().getIRI());
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldUpdateDeviceLastHeartbeat(){
        OffsetDateTime newHeartbeat = OffsetDateTime.parse("2026-12-26T13:00:00+02:00");
        ontologyService.updateDataProperty("esp32_01", "hasLastHeartbeat", newHeartbeat);
        Set<OWLLiteral> lastHeartbeat = ontologyService.getDataPropertyValues("esp32_01", "hasLastHeartbeat");
        int size = lastHeartbeat.size();
        assertEquals(1, size);
        OWLLiteral literal = lastHeartbeat.iterator().next();
        OffsetDateTime heartbeat = OffsetDateTime.parse(literal.getLiteral());
        assertEquals(newHeartbeat.toInstant(), heartbeat.toInstant());
        assertEquals(OWL2Datatype.XSD_DATE_TIME.getIRI(), literal.getDatatype().getIRI());
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldRemoveTaskAssignment(){
        Set<OWLNamedIndividual> initialAssignment = ontologyService.getObjectPropertyValues("temperatureTask_01", "assignedTo");
        assertEquals(1, initialAssignment.size());
        OWLNamedIndividual assignment = initialAssignment.iterator().next();
        String taskAssignment = assignment.getIRI().getShortForm();
        assertEquals("esp32_01", taskAssignment); 
        ontologyService.updateObjectProperty("temperatureTask_01", "hasTaskState", "interrupted");
        ontologyService.removeObjectProperty("temperatureTask_01", "assignedTo", "esp32_01");
        Set<OWLNamedIndividual> finalAssignment = ontologyService.getObjectPropertyValues("temperatureTask_01", "assignedTo");
        assertTrue(finalAssignment.isEmpty());
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }

    @Test
    public void shouldInferFailedDevice(){
        Set<OWLNamedIndividual> initialFailedDevices = ontologyService.getIndividualsByClass("FailedDevice");
        assertTrue(initialFailedDevices.isEmpty());
        ontologyService.updateObjectProperty("esp32_01", "hasDeviceState", "failed");
        Set<OWLNamedIndividual> failedDevices = ontologyService.getIndividualsByClass("FailedDevice");
        assertEquals(1, failedDevices.size());
        OWLNamedIndividual failedDevice = failedDevices.iterator().next();
        String device = failedDevice.getIRI().getShortForm();
        assertEquals("esp32_01", device);
        boolean consistency = ontologyService.isConsistent();
        assertTrue(consistency);
    }
}
