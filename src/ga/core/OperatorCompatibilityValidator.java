package ga.core;

import ga.crossover.CrossoverStrategy;

public class OperatorCompatibilityValidator {

    public static void validateCrossover(Chromosome sampleChromosome, CrossoverStrategy crossover) {
        if (sampleChromosome == null || crossover == null) {
            throw new IllegalArgumentException("Chromosome and CrossoverStrategy must not be null.");
        }

        if (!crossover.supports(sampleChromosome)) {
            throw new IllegalArgumentException(
                "Incompatible Operator: " + crossover.getClass().getSimpleName() +
                " does not support chromosome type " + sampleChromosome.getClass().getSimpleName()
            );
        }
    }

    public static void validate(GAConfig config) {
    if (config.getChromosomeFactory() == null || config.getFitnessFunction() == null
            || config.getSelection() == null || config.getCrossover() == null
            || config.getMutation() == null || config.getReplacement() == null) {
        throw new IllegalArgumentException("GAConfig is missing a required component.");
    }
    if (config.getFeasibilityChecker() != null && config.getInfeasibilityHandler() == null) {
        throw new IllegalArgumentException("A FeasibilityChecker needs an InfeasibilityHandler.");
    }
    Chromosome sample = config.getChromosomeFactory().create(new java.util.Random());
    validateCrossover(sample, config.getCrossover());
    config.getMutation().ensureSupported(sample);
}
}