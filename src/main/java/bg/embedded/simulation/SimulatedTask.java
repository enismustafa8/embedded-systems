package bg.embedded.simulation;

public final class SimulatedTask {
    private final String individualName;
    private final String taskId;
    private final int priority;
    private final int executionTime;
    private final Integer measurementInterval;
    private String assignedDeviceId;
    private TaskState state;

    public SimulatedTask(String individualName, String taskId, int priority, int executionTime, Integer measurementInterval, String assignedDeviceId, TaskState state){
        this.individualName = individualName;
        this.taskId = taskId;
        this.priority = priority;
        this.executionTime = executionTime;
        this.measurementInterval = measurementInterval;
        this.assignedDeviceId = assignedDeviceId;
        this.state = state;
        if (individualName == null || individualName.isBlank()){
            throw new IllegalArgumentException("The individual name can't be null");
        }
        if (taskId == null || taskId.isBlank()){
            throw new IllegalArgumentException("The TaskID can't be null");
        }
        if (priority <= 0){
            throw new IllegalArgumentException("The priority can't be 0 or below 0");
        }
        if (executionTime <= 0){
            throw new IllegalArgumentException("The Execution time can't be 0 or below 0");
        }
        if (measurementInterval != null && measurementInterval <= 0) {
            throw new IllegalArgumentException("Measurement interval must be positive");
        }
        if (assignedDeviceId != null && assignedDeviceId.isBlank()) {
            throw new IllegalArgumentException("Assigned device ID cannot be blank");
        }
        if (state == null){
            throw new IllegalArgumentException("The state can't be null");
        }
        if(state == TaskState.RUNNING && assignedDeviceId == null){
            throw new IllegalArgumentException("Running task must have an assigned device");
        }
    }

    public String getIndividualName() {
        return individualName;
    }

    public String getTaskId() {
        return taskId;
    }

    public int getPriority() {
        return priority;
    }

    public int getExecutionTime() {
        return executionTime;
    }

    public Integer getMeasurementInterval() {
        return measurementInterval;
    }

    public String getAssignedDeviceId() {
        return assignedDeviceId;
    }

    public TaskState getState() {
        return state;
    }

    public void assignTo(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or blank");
        }

        if (state == TaskState.COMPLETED) {
            throw new IllegalStateException("Cannot assign a completed task");
        }

        assignedDeviceId = deviceId;
        state = TaskState.RUNNING;
    }

    public void interrupt(){
        if(state != TaskState.RUNNING){
            throw new  IllegalStateException("Should be running");
        }
        assignedDeviceId = null;
        state = TaskState.INTERRUPTED;
    }

    public void markPending(){
        if(state != TaskState.INTERRUPTED){
            throw new  IllegalStateException("Transition only INTERRUPTED to PENDING");
        }
        assignedDeviceId = null;
        state = TaskState.PENDING;
    }

    public void complete() {
        if (state != TaskState.RUNNING) {
            throw new IllegalStateException("Only running tasks can be completed");
        }
        assignedDeviceId = null;
        state = TaskState.COMPLETED;
    }
}
