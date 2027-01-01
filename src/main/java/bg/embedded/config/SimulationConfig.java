package bg.embedded.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import bg.embedded.agents.AgentRunner;
import bg.embedded.ontology.OntologyService;
import bg.embedded.simulation.SimulatedDevice;
import bg.embedded.simulation.SimulatedDeviceLoader;
import bg.embedded.simulation.SimulatedSensor;
import bg.embedded.simulation.SimulatedSensorLoader;
import bg.embedded.simulation.SimulatedTask;
import bg.embedded.simulation.SimulatedTaskLoader;
import bg.embedded.simulation.SimulationEngine;

@Configuration
public class SimulationConfig {

    @Bean(destroyMethod = "close")
    public OntologyService ontologyService() {
        return new OntologyService();
    }

    @Bean(initMethod = "start", destroyMethod = "close")
    public SimulationEngine simulationEngine(OntologyService ontologyService) {

        SimulatedDeviceLoader deviceLoader = new SimulatedDeviceLoader(ontologyService);
        SimulatedSensorLoader sensorLoader = new SimulatedSensorLoader(ontologyService);
        SimulatedTaskLoader taskLoader = new SimulatedTaskLoader(ontologyService);

        List<SimulatedDevice> devices = deviceLoader.loadDevices();
        List<SimulatedSensor> sensors = sensorLoader.loadSensors();
        List<SimulatedTask> tasks = taskLoader.loadTasks();

        return new SimulationEngine(devices, sensors, tasks);
    }

    @Bean(initMethod = "start")
        public AgentRunner agentRunner(SimulationEngine simulationEngine) {
            return new AgentRunner(simulationEngine);
        }
}