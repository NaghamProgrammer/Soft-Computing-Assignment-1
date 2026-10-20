package ga.replacement;

import ga.core.Chromosome;
import ga.core.Population;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class SteadyStateReplacement implements ReplacementStrategy {

    private int k;

    public SteadyStateReplacement(int k) {
        this.k = k;
    }

    @Override
    public boolean supports(Population population, Chromosome[] offspring) {
        return true;
    }

    @Override
    public Population replace(Population population, Chromosome[] offspring) {
        if (population == null || offspring == null) {
            throw new IllegalArgumentException("Arguments cannot be null.");
        }

        if (this.k > population.size()) {
            throw new IllegalArgumentException("K cannot exceed the population size.");
        }
        Random random = new Random();

        // Create a copy of the population members to avoid modifying the original
        List<Chromosome> newPopulation = new ArrayList<>(population.getMembers());

        List<Integer> targetIndices = new ArrayList<>();
        Set<Chromosome> seenParents = new HashSet<>();

        // Select K parents from the population
        for (int i = 0; i < k; i++) {
            int randomIndex = random.nextInt(newPopulation.size());
            Chromosome parent = newPopulation.get(randomIndex);

            // If the same individual was selected more than once it frees only one slot.
            if (!seenParents.contains(parent)) {
                seenParents.add(parent);
                targetIndices.add(randomIndex);
            }
            // Why not decrement i and try again? Because we want to allow the possibility of selecting the same individual (parent) multiple times, but only free one slot for it.
        }

        // If there are fewer offspring than freed slots, the remaining parents stay in place. Extra offspring that have no slot left are discarded.
        int replacements = Math.min(offspring.length, targetIndices.size());

        // Each offspring takes the population slot of the i-th distinct selected parent.
        for (int i = 0; i < replacements; i++) {
            int popIndex = targetIndices.get(i);
            newPopulation.set(popIndex, offspring[i]);
        }

        return new Population(newPopulation);
    }
}