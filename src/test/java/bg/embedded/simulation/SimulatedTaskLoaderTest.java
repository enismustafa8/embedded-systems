package bg.embedded.simulation;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import bg.embedded.ontology.OntologyService;

class SimulatedTaskLoaderTest {

    @Test
    void shouldLoadFiveTasks() {
        try (OntologyService service = new OntologyService()) {
            SimulatedTaskLoader loader =
                new SimulatedTaskLoader(service);

            List<SimulatedTask> tasks = loader.loadTasks();

            assertEquals(5, tasks.size());
        }
    }

    @Test
    void shouldLoadTemperatureTaskCorrectly() {
        try (OntologyService service = new OntologyService()) {
            SimulatedTaskLoader loader =
                new SimulatedTaskLoader(service);

            SimulatedTask task = loader.loadTasks().stream()
                .filter(t -> t.getIndividualName()
                    .equals("temperatureTask_01"))
                .findFirst()
                .orElseThrow();

            assertEquals("TASK-TEMP-01", task.getTaskId());
            assertEquals(4, task.getPriority());
            assertEquals(100, task.getExecutionTime());
            assertEquals(5000, task.getMeasurementInterval());
            assertEquals("ESP32-01", task.getAssignedDeviceId());
            assertEquals(TaskState.RUNNING, task.getState());
        }
    }

    @Test
    void shouldLoadProcessingTaskWithoutMeasurementInterval() {
        try (OntologyService service = new OntologyService()) {
            SimulatedTaskLoader loader =
                new SimulatedTaskLoader(service);

            SimulatedTask task = loader.loadTasks().stream()
                .filter(t -> t.getIndividualName()
                    .equals("processingTask_01"))
                .findFirst()
                .orElseThrow();

            assertNull(task.getMeasurementInterval());
            assertEquals("ESP32-05", task.getAssignedDeviceId());
            assertEquals(TaskState.RUNNING, task.getState());
        }
    }

    @Test
    void shouldLoadAllTasksAsRunning() {
        try (OntologyService service = new OntologyService()) {
            SimulatedTaskLoader loader =
                new SimulatedTaskLoader(service);

            List<SimulatedTask> tasks = loader.loadTasks();

            assertTrue(tasks.stream().allMatch(
                task -> task.getState() == TaskState.RUNNING
            ));

            assertTrue(tasks.stream().allMatch(
                task -> task.getAssignedDeviceId() != null
            ));
        }
    }

    @Test
    void shouldRejectNullOntologyService() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new SimulatedTaskLoader(null)
        );
    }
}