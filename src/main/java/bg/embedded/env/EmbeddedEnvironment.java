package bg.embedded.env;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import bg.embedded.simulation.DeviceSnapshot;
import bg.embedded.simulation.SimulationEngine;
import jason.asSyntax.ASSyntax;
import jason.asSyntax.Literal;
import jason.environment.Environment;

public class EmbeddedEnvironment extends Environment {
    
    private SimulationEngine simulationEngine;

    private final ScheduledExecutorService perceptScheduler = Executors.newSingleThreadScheduledExecutor();

    private ScheduledFuture<?> perceptUpdateTask;
    
    @Override
    public void init(String[] args){
        System.out.println("Embedded environment initialized");
    }

    public void setSimulationEngine(SimulationEngine simulationEngine){
        if(simulationEngine == null){
            throw new IllegalArgumentException("Simulation engine must not be null");
        }
        this.simulationEngine = simulationEngine;
    }

    public synchronized void refreshPercepts(){
        if(simulationEngine == null){
            throw new IllegalStateException("Simulation engine must not be null");
        }

        List<DeviceSnapshot> deviceSnapshots = simulationEngine.getDeviceSnapshots();
        
        clearPercepts();
        
        for(DeviceSnapshot device : deviceSnapshots){
            String deviceId = device.deviceId();
            double batteryLevel = device.batteryPercent();
            double cpuLoad = device.cpuLoad();
            String state = device.state().name().toLowerCase(Locale.ROOT);
            long elapsedSeconds = Duration.between(device.lastHeartbeat(), OffsetDateTime.now()).toSeconds();

            addPercept(ASSyntax.createLiteral("device_state", ASSyntax.createString(deviceId), ASSyntax.createAtom(state)));
    
            addPercept(ASSyntax.createLiteral("battery_level", ASSyntax.createString(deviceId), ASSyntax.createNumber(batteryLevel)));
    
            addPercept(ASSyntax.createLiteral("cpu_load", ASSyntax.createString(deviceId), ASSyntax.createNumber(cpuLoad)));
        
            addPercept(ASSyntax.createLiteral("heartbeat_age", ASSyntax.createString(deviceId), ASSyntax.createNumber(elapsedSeconds)));
        }
        
        informAgsEnvironmentChanged();

    }

    @Override
    public synchronized Collection<Literal> getPercepts(String agName){
        return super.getPercepts(agName);
    }
    
    public synchronized void startPerceptUpdates(){
        if (perceptUpdateTask != null && !perceptUpdateTask.isDone()) {
            return;
        }
        perceptUpdateTask = perceptScheduler.scheduleAtFixedRate(this::refreshPercepts, 5, 5, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void stop(){
        if (perceptUpdateTask != null){
            perceptUpdateTask.cancel(false);
        }
        perceptScheduler.shutdown();
        super.stop();

    }

}
