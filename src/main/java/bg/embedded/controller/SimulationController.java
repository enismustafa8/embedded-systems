package bg.embedded.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import bg.embedded.simulation.DeviceSnapshot;
import bg.embedded.simulation.SensorSnapshot;
import bg.embedded.simulation.SimulationEngine;

@RestController
@RequestMapping("/api")
public class SimulationController {

    private final SimulationEngine engine;

    public SimulationController(SimulationEngine engine) {
        this.engine = engine;
    }

    @GetMapping("/devices")
    public List<DeviceSnapshot> getDevices(){
        return engine.getDeviceSnapshots();
    }

    @GetMapping("/sensors")
    public List<SensorSnapshot> getSensors(){
        return engine.getSensorSnapshots();
    }

    @PostMapping("/devices/{deviceId}/fail")
    public void failDevice(@PathVariable("deviceId") String deviceId){
        try{
            engine.failDevice(deviceId);
        } catch(IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @PostMapping("/devices/{deviceId}/recover")
    public void recoverDevice(@PathVariable("deviceId") String deviceId){
        try{
            engine.recoverDevice(deviceId);
        } catch(IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch(IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        }
    }   

}