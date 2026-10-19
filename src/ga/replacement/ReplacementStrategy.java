package ga.replacement;

import ga.core.Chromosome;
import ga.core.Population;

public interface ReplacementStrategy {
    // Determines if this replacement strategy can be applied to the given population
    boolean supports(Population population);

    // Applies the replacement strategy to the given population and returns a new population
    Population replace(Population population, Chromosome[] offspring);

    // Runtime check to guard against unsupported population types
    default void ensureSupported(Population population) {
        if (!supports(population)) {
            throw new IllegalArgumentException(population.getClass().getSimpleName() + " is not supported by " + this.getClass().getSimpleName());
        }
    }
}