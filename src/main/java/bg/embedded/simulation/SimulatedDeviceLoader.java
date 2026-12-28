package bg.embedded.simulation;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import bg.embedded.ontology.OntologyService;

public class SimulatedDeviceLoader {

    private final OntologyService ontologyService;    
    
    public SimulatedDeviceLoader(OntologyService ontologyService){
        if (ontologyService == null){
            throw new IllegalArgumentException("OntologyService must not be null.");
        }
        this.ontologyService = ontologyService;
    }
    
    public List<SimulatedDevice> loadDevices(){
        List<SimulatedDevice> devices = new ArrayList<>();

        Set<OWLNamedIndividual> deviceIndividuals = ontologyService.getIndividualsByClass("EmbeddedSystem");
        Set<OWLNamedIndividual> batteryIndividuals = ontologyService.getIndividualsByClass("Battery");

        for (OWLNamedIndividual deviceIndividual : deviceIndividuals){
            String individualName = deviceIndividual.getIRI().getShortForm();

            String deviceId = getRequiredDataValue(individualName, "hasDeviceID").getLiteral();
            double cpuLoad = getRequiredDataValue(individualName, "hasCPULoad").parseDouble();
            int freeMemory = getRequiredDataValue(individualName, "hasFreeMemory").parseInteger();
            String heartbeat = getRequiredDataValue(individualName, "hasLastHeartbeat").getLiteral();
            OffsetDateTime lastHeartbeat = OffsetDateTime.parse(heartbeat);
            
            OWLNamedIndividual stateIndividual = getRequiredObjectValue(individualName, "hasDeviceState");
            String stateName = stateIndividual.getIRI().getShortForm().toUpperCase(Locale.ROOT);
            DeviceState state = DeviceState.valueOf(stateName);
            
            Set<OWLNamedIndividual> hardwareComponents = ontologyService.getObjectPropertyValues(individualName, "hasHardwareComponent");
            Set<OWLNamedIndividual> deviceBatteries = new HashSet<>(hardwareComponents);
            deviceBatteries.retainAll(batteryIndividuals);
            if (deviceBatteries.size() != 1){
                throw new IllegalArgumentException("Expected exactly one battery for " + individualName);
            }
            OWLNamedIndividual batteryIndividual = deviceBatteries.iterator().next();
            String batteryName = batteryIndividual.getIRI().getShortForm();
            double batteryPercent = getRequiredDataValue(batteryName, "hasBatteryLevel").parseDouble();
            //System.out.println(individualName + " " + deviceId);
            
            SimulatedDevice simulatedDevice = new SimulatedDevice(individualName, deviceId, batteryPercent, cpuLoad, freeMemory, lastHeartbeat, state);
            devices.add(simulatedDevice);
        }

        return devices;
    }

    public OWLLiteral getRequiredDataValue(String individualName, String propertyName){
        Set<OWLLiteral> propertyValues = ontologyService.getDataPropertyValues(individualName, propertyName);

        if (propertyValues.size() != 1){
            throw new IllegalStateException(
                "Expected exactly one " + propertyName + " value for " + individualName
            );
        }

        return propertyValues.iterator().next();
    }

    private OWLNamedIndividual getRequiredObjectValue(String individualName, String propertyName){
        Set<OWLNamedIndividual> propertyValues = ontologyService.getObjectPropertyValues(individualName, propertyName);
        
        if (propertyValues.size() != 1){
            throw new IllegalStateException(
                "Expected exactly one " + propertyName + " value for " + individualName
            );
        }

        return propertyValues.iterator().next();
    }
}   

