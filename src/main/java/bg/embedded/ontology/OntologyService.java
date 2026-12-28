
package bg.embedded.ontology;

import java.io.IOException;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.NodeSet;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.vocab.OWL2Datatype;

public class OntologyService implements AutoCloseable{
    
    private OWLOntologyManager manager;
    private OWLOntology ontology;
    private OWLReasoner reasoner;
    private OWLDataFactory dataFactory;

    private static final String NAMESPACE = "http://www.semanticweb.org/enis/ontologies/embedded-systems#";

    public OntologyService(){
        manager = OWLManager.createOWLOntologyManager();
        dataFactory = manager.getOWLDataFactory();

        InputStream inputStream = getClass().getResourceAsStream("/ontology/embedded-systems.owl");
        if(inputStream == null){
            throw new IllegalStateException("Could not find the Ontology file");
        }
        try(inputStream){
            ontology = manager.loadOntologyFromOntologyDocument(inputStream);
        }
        catch(IOException | OWLOntologyCreationException e){
            throw new IllegalStateException("Failed to load the ontology.", e);
        }
        ReasonerFactory factory = new ReasonerFactory();
        reasoner = factory.createReasoner(ontology);
    }
    public int getAxiomCount(){
        return ontology.getAxiomCount();
    }
    public boolean isConsistent(){
        return reasoner.isConsistent();
    }
    private OWLClass getOWLClass(String className){
        String iri = NAMESPACE + className;
        IRI i = IRI.create(iri);
        OWLClass owlclass = dataFactory.getOWLClass(i);
        return owlclass;
    }
    public Set<OWLNamedIndividual> getIndividualsByClass(String className){
        OWLClass owlclass = getOWLClass(className);
        NodeSet<OWLNamedIndividual> instances = reasoner.getInstances(owlclass, false);
        Set<OWLNamedIndividual> individuals = instances.getFlattened();
        return individuals;
    }
    
    private OWLNamedIndividual getOWLIndividual(String individualName){
        String iri = NAMESPACE + individualName;
        IRI i = IRI.create(iri);
        OWLNamedIndividual individual = dataFactory.getOWLNamedIndividual(i);
        return individual;
    }

    private OWLObjectProperty getOWLObjectProperty(String propertyName){
        String iri = NAMESPACE + propertyName;
        IRI i = IRI.create(iri);
        OWLObjectProperty objectProperty = dataFactory.getOWLObjectProperty(i);
        return objectProperty;
    }

    public Set<OWLNamedIndividual> getObjectPropertyValues(String individualName, String propertyName){
        OWLNamedIndividual individual = getOWLIndividual(individualName);
        OWLObjectProperty objectProperty = getOWLObjectProperty(propertyName);
        NodeSet<OWLNamedIndividual> values = reasoner.getObjectPropertyValues(individual, objectProperty);
        Set<OWLNamedIndividual> result = values.getFlattened();
        return result;
    }

    private OWLDataProperty getOWLDataProperty(String propertyName){
        String iri = NAMESPACE + propertyName;
        IRI i = IRI.create(iri);
        OWLDataProperty dataProperty = dataFactory.getOWLDataProperty(i);
        return dataProperty;
    }

    public Set<OWLLiteral> getDataPropertyValues(String individualName, String propertyName){
        OWLNamedIndividual individual = getOWLIndividual(individualName);
        OWLDataProperty dataProperty = getOWLDataProperty(propertyName);
        Set<OWLLiteral> values = reasoner.getDataPropertyValues(individual, dataProperty);
        return values;
    }

    public void updateObjectProperty(String individualName, String propertyName, String newValueName){
        OWLNamedIndividual individual = getOWLIndividual(individualName);
        OWLObjectProperty property = getOWLObjectProperty(propertyName);
        OWLNamedIndividual newValue = getOWLIndividual(newValueName);
        OWLObjectPropertyAssertionAxiom newAxiom = dataFactory.getOWLObjectPropertyAssertionAxiom(property, individual, newValue);
        Set<OWLObjectPropertyAssertionAxiom> oldAxioms = ontology.getObjectPropertyAssertionAxioms(individual);
        for (OWLObjectPropertyAssertionAxiom axiom : oldAxioms) {
            if (axiom.getProperty().equals(property)){
                ontology.removeAxiom(axiom);
            }
        }
        ontology.addAxiom(newAxiom);
        reasoner.flush();   
    }

    public void updateDataProperty(String individualName, String propertyName, OWLLiteral newValue){
        OWLNamedIndividual individual = getOWLIndividual(individualName);
        OWLDataProperty property = getOWLDataProperty(propertyName);
        OWLDataPropertyAssertionAxiom newAxiom = dataFactory.getOWLDataPropertyAssertionAxiom(property, individual, newValue);
        Set<OWLDataPropertyAssertionAxiom> oldAxiom = ontology.getDataPropertyAssertionAxioms(individual);
        for (OWLDataPropertyAssertionAxiom axiom : oldAxiom) {
            if(axiom.getProperty().equals(property)){
                ontology.removeAxiom(axiom);
            }
        }
        ontology.addAxiom(newAxiom);
        reasoner.flush();
    }
    public void updateDataProperty(String individualName, String propertyName, double newValue){
        OWLLiteral newLiteral = dataFactory.getOWLLiteral(newValue);
        updateDataProperty(individualName, propertyName, newLiteral);
    }

    public void updateDataProperty(String individualName, String propertyName, String newValue){
        OWLLiteral newLiteral = dataFactory.getOWLLiteral(newValue);
        updateDataProperty(individualName, propertyName, newLiteral);
    }

    public void updateDataProperty( String individualName, String propertyName, int newValue, OWL2Datatype datatype){
        String strValue = String.valueOf(newValue);
        OWLLiteral newLiteral = dataFactory.getOWLLiteral(strValue, datatype);
        updateDataProperty(individualName, propertyName, newLiteral);
    }

    public void updateDataProperty(String individualName, String propertyName, OffsetDateTime newValue){
        String strValue = newValue.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        OWLLiteral newLiteral = dataFactory.getOWLLiteral(strValue, OWL2Datatype.XSD_DATE_TIME);
        updateDataProperty(individualName, propertyName, newLiteral);
    }

    public void removeObjectProperty(String individualName, String propertyName, String valueName){
        OWLNamedIndividual individual = getOWLIndividual(individualName);
        OWLObjectProperty property = getOWLObjectProperty(propertyName);
        OWLNamedIndividual value = getOWLIndividual(valueName);
        OWLObjectPropertyAssertionAxiom axiom = dataFactory.getOWLObjectPropertyAssertionAxiom(property, individual, value);
        ontology.removeAxiom(axiom);
        reasoner.flush();
    }

    @Override
    public void close(){
        reasoner.dispose();
    }
}
