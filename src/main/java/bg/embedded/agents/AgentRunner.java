package bg.embedded.agents;

import bg.embedded.env.EmbeddedEnvironment;
import bg.embedded.simulation.SimulationEngine;
import jason.JasonException;
import jason.infra.local.RunLocalMAS;

public class AgentRunner {

    private final SimulationEngine simulationEngine;
    private RunLocalMAS runtime;

    public AgentRunner(SimulationEngine simulationEngine) {
        this.simulationEngine = simulationEngine;
    }

    public void start() throws JasonException {

        runtime = new RunLocalMAS();

        int result = runtime.init(
            new String[]{
                "embedded-systems.mas2j",
                "--no-net"
            }
        );

        if (result != 0) {
            throw new IllegalStateException(
                "Failed to initialize Jason: " + result
            );
        }

        runtime.create();

        EmbeddedEnvironment environment =
            (EmbeddedEnvironment) runtime
                .getEnvironmentInfraTier()
                .getUserEnvironment();

        environment.setSimulationEngine(simulationEngine);

        environment.refreshPercepts();
        
        runtime.start();

        environment.startPerceptUpdates();

        System.out.println("Jason runtime started");
    }
}