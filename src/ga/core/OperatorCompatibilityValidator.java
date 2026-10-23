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
}