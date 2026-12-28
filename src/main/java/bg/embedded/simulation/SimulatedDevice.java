package bg.embedded.simulation;

import java.time.OffsetDateTime;

public final class SimulatedDevice {
    private final String individualName;
    private final String deviceId;
    private double batteryPercent;
    private double cpuLoad;
    private int freeMemory;
    private OffsetDateTime lastHeartbeat;
    private DeviceState state;

    public SimulatedDevice(String individualName, String deviceId, double batteryPercent, double cpuLoad, int freeMemory, OffsetDateTime lastHeartbeat, DeviceState state){
        if (individualName == null || individualName.isBlank()){
            throw new IllegalArgumentException("The individual name coant be empty");
        }

        if (deviceId == null || deviceId.isBlank()){
            throw new IllegalArgumentException("The device ID coant be empty");
        }
        this.individualName = individualName;
        this.deviceId = deviceId;
        setBatteryPercent(batteryPercent);
        setCpuLoad(cpuLoad);
        setFreeMemory(freeMemory);
        setLastHeartbeat(lastHeartbeat);
        setState(state);
    }

    public String getIndividualName(){
        return individualName;
    }
    
    public String getDeviceId(){
        return deviceId;
    }

    public double getBatteryPercent(){
        return batteryPercent;
    }

    public double getCpuLoad(){
        return cpuLoad;
    }

    public int getFreeMemory(){
        return freeMemory;
    }

    public OffsetDateTime getLastHeartbeat(){
        return lastHeartbeat;
    }

    public DeviceState getState(){
        return state;
    }

    public void setBatteryPercent(double batteryPercent){
        if (Double.isNaN(batteryPercent) || batteryPercent < 0 || batteryPercent > 100){
            throw new IllegalArgumentException("Battery percent could not be under 0% and over 100%");
        }
        this.batteryPercent = batteryPercent;
    }

    public void setCpuLoad(double cpuLoad){
        if (Double.isNaN(cpuLoad) || cpuLoad < 0 || cpuLoad > 100){
            throw new IllegalArgumentException("CPU load could not be under 0% and over 100%");
        }
        this.cpuLoad = cpuLoad;
    }

    public void setFreeMemory(int freeMemory){
        if (freeMemory < 0){
            throw new IllegalArgumentException("Memory counld not have a negative value");
        }
        this.freeMemory = freeMemory;
    }

    public void setLastHeartbeat(OffsetDateTime lastHeartbeat){
        if (lastHeartbeat == null){
            throw new IllegalArgumentException("Last Heartbeat should not be empty");
        }
        this.lastHeartbeat = lastHeartbeat;
    }

    public void setState(DeviceState state){
        if (state == null){
            throw new IllegalArgumentException("The state of the device should be one of these OPERATIONAL, FAILED, OVERLOADED, STANDBY");
        }
        this.state = state;
    }
}
