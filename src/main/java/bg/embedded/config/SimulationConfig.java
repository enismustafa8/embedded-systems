package bg.embedded.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import bg.embedded.agents.AgentRunner;
import bg.embedded.ontology.OntologyService;
import bg.embedded.simulation.SimulatedDeviceLoader;
import bg.embedded.simulation.SimulatedSensorLoader;
import bg.embedded.simulation.SimulationEngine;

@Configuration
public class SimulationConfig {

    @Bean(destroyMethod = "close")
    public OntologyService ontologyService() {
        return new OntologyService();
    }

    @Bean(initMethod = "start", destroyMethod = "close")
    public SimulationEngine simulationEngine(
            OntologyService ontologyService) {

        SimulatedDeviceLoader deviceLoader =
                new SimulatedDeviceLoader(ontologyService);

        SimulatedSensorLoader sensorLoader =
                new SimulatedSensorLoader(ontologyService);

        return new SimulationEngine(
                deviceLoader.loadDevices(),
                sensorLoader.loadSensors()
        );
    }

    @Bean(initMethod = "start")
        public AgentRunner agentRunner(SimulationEngine simulationEngine) {
        return new AgentRunner(simulationEngine);
        }
}