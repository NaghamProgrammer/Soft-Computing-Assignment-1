package ga.mutation;

import java.util.Random;
import ga.core.Chromosome;
import ga.core.BinaryChromosome;
import ga.core.IntegerChromosome;
import ga.core.FloatChromosome;

public class SwapMutation implements MutationStrategy {
    @Override
    public boolean supports(Chromosome chromosome) {
        return chromosome instanceof BinaryChromosome
            || chromosome instanceof IntegerChromosome
            || chromosome instanceof FloatChromosome;
    }

    @Override
    public Chromosome mutate(Chromosome chromosome, double pm, Random random) {
        requireSupports(chromosome);
        if (pm < 0 || pm > 1) {
            throw new IllegalArgumentException("Mutation probability pm must be in the range [0, 1]");
        }
        else if (pm == 0 || chromosome.length() < 2) {
            // No mutation occurs (not enough genes to swap or mutation probability is zero)
            return chromosome.copy();
        }

        // Clone the genes to avoid modifying the original chromosome as it might be reused across different generations
        Chromosome mutatedChromosome = chromosome.copy();

        // Iterate through each gene and apply mutation with probability pm
        for (int i = 0; i < mutatedChromosome.length(); i++) {
            if (random.nextDouble() < pm) {
                int j = random.nextInt(mutatedChromosome.length());
                if (i == j) {
                    // Ensure we don't swap the same gene with itself
                    j = (j + 1) % mutatedChromosome.length();
                }
                mutatedChromosome.swapGenes(i, j);
            }
        }

        return mutatedChromosome;
    }
}