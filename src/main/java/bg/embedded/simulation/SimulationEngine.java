package bg.embedded.simulation;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SimulationEngine implements AutoCloseable {

    private final List<SimulatedDevice> devices;
    private final ScheduledExecutorService scheduler;
    private ScheduledFuture<?> simulationTask;
    private final List<SimulatedSensor> sensors;
    private final Random random;
    private final List<SimulatedTask> tasks;

    public SimulationEngine(List<SimulatedDevice> devices, List<SimulatedSensor> sensors, List<SimulatedTask> tasks) {

        if (devices == null || devices.isEmpty()) {
            throw new IllegalArgumentException("Device list must not be null or empty!");
        }

        if (sensors == null) {
            throw new IllegalArgumentException("Sensor list must not be null!");
        }

        if (tasks == null) {
            throw new IllegalArgumentException("Tasks cannot be null");
        }

        this.tasks = List.copyOf(tasks);
        this.devices = List.copyOf(devices);
        this.sensors = List.copyOf(sensors);
        this.random = new Random();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public SimulationEngine(List<SimulatedDevice> devices) {
        this(devices, List.of(), List.of());
    }

    public SimulationEngine(List<SimulatedDevice> devices, List<SimulatedSensor> sensors) {
        this(devices, sensors, List.of());
    }

    public synchronized void tick(){
        for(SimulatedDevice device : devices){
            if (device.getState() == DeviceState.FAILED){
                continue;
            }
            double batteryPercent = device.getBatteryPercent();
            batteryPercent -= 0.1;
            batteryPercent = Math.max(0, batteryPercent);
            device.setBatteryPercent(batteryPercent);
            if (batteryPercent == 0.0){
                device.setState(DeviceState.FAILED);
                continue;
            }

            double cpuLoad = device.getCpuLoad();
            cpuLoad += random.nextInt(-5, 6);
            cpuLoad = Math.max(0, cpuLoad);
            cpuLoad = Math.min(100, cpuLoad);
            device.setCpuLoad(cpuLoad);

            int freeMemory = device.getFreeMemory();
            freeMemory += random.nextInt(-5, 6);
            freeMemory = Math.max(0, freeMemory);
            device.setFreeMemory(freeMemory);

            device.setLastHeartbeat(OffsetDateTime.now());
            updateSensors(device);
        }
    }

    public synchronized void failDevice(String deviceId){
        for (SimulatedDevice device : devices) {
            if (device.getDeviceId().equals(deviceId)) {
                device.setState(DeviceState.FAILED);
                return;
            }
        }
        throw new DeviceNotFoundException(deviceId);
    }

    public synchronized void recoverDevice(String deviceId) {
        for (SimulatedDevice device : devices) {
            if (device.getDeviceId().equals(deviceId)) {

                if (device.getBatteryPercent() == 0) {
                    throw new IllegalStateException("A device can't operate with 0% battery");
                }

                device.setState(DeviceState.OPERATIONAL);
                device.setLastHeartbeat(OffsetDateTime.now());
                return;
            }
        }

        throw new DeviceNotFoundException(deviceId);
    }

    public synchronized void start(){
        if (simulationTask != null && !simulationTask.isDone()){
            return;
        }
        simulationTask = scheduler.scheduleAtFixedRate(this::tick, 0, 5, TimeUnit.SECONDS);
    } 
    
    public synchronized void stop(){
        if (simulationTask != null) {
            simulationTask.cancel(false);
        }
    }

    @Override
    public synchronized void close(){
        stop();
        scheduler.shutdown();
    }

    public synchronized List<DeviceSnapshot> getDeviceSnapshots() {
        List<DeviceSnapshot> snapshots = new ArrayList<>();
        for(SimulatedDevice device: devices){
            DeviceSnapshot snapshot = new DeviceSnapshot(
            device.getIndividualName(),
            device.getDeviceId(),
            device.getBatteryPercent(),
            device.getCpuLoad(),
            device.getFreeMemory(),
            device.getLastHeartbeat(),
            device.getState()
        );

            snapshots.add(snapshot);
        }
        
        return List.copyOf(snapshots);
    }

    private void updateSensors(SimulatedDevice device) {

        for (SimulatedSensor sensor : sensors) {

            if (!sensor.getDeviceId().equals(device.getDeviceId())) {
                continue;
            }

            double value = sensor.getMeasurementValue();

            switch (sensor.getSensorType()) {

                case TEMPERATURE:
                    value += random.nextDouble(-0.5, 0.5);
                    value = Math.max(-20, Math.min(50, value));
                    break;

                case HUMIDITY:
                    value += random.nextDouble(-2, 2);
                    value = Math.max(0, Math.min(100, value));
                    break;

                case LIGHT:
                    value += random.nextDouble(-20, 20);
                    value = Math.max(0, Math.min(1000, value));
                    break;
            }

            sensor.setMeasurementValue(value);
            sensor.setLastMeasurementTime(OffsetDateTime.now());
        }
    }

    public synchronized List<SensorSnapshot> getSensorSnapshots() {

        List<SensorSnapshot> snapshots = new ArrayList<>();

        for (SimulatedSensor sensor : sensors) {

            SensorSnapshot snapshot = new SensorSnapshot(
                sensor.getIndividualName(),
                sensor.getDeviceId(),
                sensor.getSensorType(),
                sensor.getMeasurementValue(),
                sensor.getLastMeasurementTime()
            );

            snapshots.add(snapshot);
        }

        return List.copyOf(snapshots);
    }

    public synchronized void setDeviceBattery(String deviceId, double batteryPercent){
        for(SimulatedDevice device : devices){
            if(device.getDeviceId().equals(deviceId)){
                device.setBatteryPercent(batteryPercent);
                return;
            }
        }
        throw new DeviceNotFoundException(deviceId);
    }

    public synchronized void setDeviceCpuLoad(String deviceId, double cpuLoad){
        for(SimulatedDevice device : devices){
            if(device.getDeviceId().equals(deviceId)){
                device.setCpuLoad(cpuLoad);
                return;
            }
        }
        throw new DeviceNotFoundException(deviceId);
    }

    public synchronized List<TaskSnapshot> getTaskSnapshots() {
        List<TaskSnapshot> snapshots = new ArrayList<>();

        for (SimulatedTask task : tasks) {
            TaskSnapshot snapshot = new TaskSnapshot(
                task.getIndividualName(),
                task.getTaskId(),
                task.getPriority(),
                task.getExecutionTime(),
                task.getMeasurementInterval(),
                task.getAssignedDeviceId(),
                task.getState()
                );

            snapshots.add(snapshot);
        }
        return List.copyOf(snapshots);
    }
    
    public synchronized List<TaskSnapshot> getTasksAssignedTo(String deviceId) {

        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Invalid device ID");
        }

        List<TaskSnapshot> result = new ArrayList<>();
        for (TaskSnapshot task : getTaskSnapshots()) {
            if (deviceId.equals(task.assignedDeviceId()) && task.state() == TaskState.RUNNING) {
                result.add(task);
            }
        }
        return List.copyOf(result);
    }

    public synchronized void interruptTask(String taskId) {
        for (SimulatedTask task : tasks) {
            if (task.getTaskId().equals(taskId)) {
                task.interrupt();
                return;
            }
        }

        throw new IllegalArgumentException("Task not found: " + taskId);
    }

    public synchronized void assignTask(String taskId, String deviceId) {

        SimulatedDevice target = null;

        for (SimulatedDevice device : devices) {
            if (device.getDeviceId().equals(deviceId)) {
                target = device;
                break;
            }
        }

        if (target == null) {
            throw new DeviceNotFoundException(deviceId);
        }

        if (target.getState() != DeviceState.OPERATIONAL
                || target.getBatteryPercent() <= 20
                || target.getCpuLoad() >= 85) {
            throw new IllegalStateException(
                "Device is not available: " + deviceId
            );
        }

        for (SimulatedTask task : tasks) {
            if (task.getTaskId().equals(taskId)) {
                task.assignTo(deviceId);
                return;
            }
        }

        throw new IllegalArgumentException(
            "Task not found: " + taskId
        );
    }
}