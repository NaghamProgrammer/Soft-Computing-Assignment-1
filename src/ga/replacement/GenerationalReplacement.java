package ga.replacement;

import java.util.Arrays;
import ga.core.Chromosome;
import ga.core.Population;

public class GenerationalReplacement implements ReplacementStrategy {
    @Override
    public boolean supports(Population population, Chromosome[] offspring) {
        return offspring.length >= population.size();
    }

    @Override
    public Population replace(Population population, Chromosome[] offspring) {
        ensureSupported(population, offspring);
        Chromosome[] nextGeneration = new Chromosome[population.size()];
        System.arraycopy(offspring, 0, nextGeneration, 0, population.size());
        return new Population(Arrays.asList(nextGeneration));
    }
}