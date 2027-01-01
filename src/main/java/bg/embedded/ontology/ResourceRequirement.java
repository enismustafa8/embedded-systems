package bg.embedded.ontology;

public record ResourceRequirement(
    String resourceType,
    double requiredAmount,
    String unit
) {}