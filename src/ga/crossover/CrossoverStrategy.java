package ga.crossover;

import ga.core.Chromosome;
import java.util.List;

public interface CrossoverStrategy {
    List<Chromosome> crossover(Chromosome parent1, Chromosome parent2);
    boolean supports(Chromosome chromosome);
}