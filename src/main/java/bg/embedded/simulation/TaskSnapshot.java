package bg.embedded.simulation;

public record TaskSnapshot(
    String individualName,
    String taskId,
    int priority,
    int executionTime,
    Integer measurementInterval,
    String assignedDeviceId,
    TaskState state
) {}