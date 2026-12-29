package bg.embedded.env;

import jason.asSyntax.ASSyntax;
import jason.asSyntax.parser.ParseException;
import jason.environment.Environment;

public class EmbeddedEnvironment extends Environment {
    
    @Override
    public void init(String[] args){
        System.out.println("Embedded environment initialized");
        
        try {
        addPercept(ASSyntax.parseLiteral("device_state(operational)"));
        addPercept(ASSyntax.parseLiteral("battery_level(85)"));
        } catch (ParseException e) {
        throw new IllegalStateException(
            "Failed to initialize environment percepts", e);
    }
    }

}
