package bg.embedded.simulation;

import java.time.OffsetDateTime;

public class SimulatedSensor {
    private final String individualName;
    private final String deviceId;
    private final SensorType type;
    private double measurementValue;
    private OffsetDateTime lastMeasurementTime;

    public SimulatedSensor(String individualName, String deviceId, SensorType type, double measurementValue, OffsetDateTime lastMeasurementTime){
        if (individualName == null || individualName.isBlank()){
            throw new IllegalArgumentException("The individual name can't be empty");
        }

        if (deviceId == null || deviceId.isBlank()){
            throw new IllegalArgumentException("The device ID coant be empty");
        }
        
        if (type == null){
            throw new IllegalArgumentException("The sensor type can't be empty.");
        }

        this.individualName = individualName;
        this.deviceId = deviceId;
        this.type = type;
        setMeasurementValue(measurementValue);
        setLastMeasurementTime(lastMeasurementTime);
    }

    public String getIndividualName(){
        return individualName;
    }

    public String getDeviceId(){
        return deviceId;
    }

    public SensorType getSensorType(){
        return type;
    }

    public double getMeasurementValue(){
        return measurementValue;
    }

    public OffsetDateTime getLastMeasurementTime(){
        return lastMeasurementTime;
    }

    public void setMeasurementValue(double measurementValue){
        if (!Double.isFinite(measurementValue)){
            throw new IllegalArgumentException("Last Measurement should not be empty");
        }
        this.measurementValue = measurementValue;
    }

    public void setLastMeasurementTime(OffsetDateTime lastMeasurementTime){
        if (lastMeasurementTime == null){
            throw new IllegalArgumentException("Last Measurement should not be empty");
        }
        this.lastMeasurementTime = lastMeasurementTime;
    }
}
