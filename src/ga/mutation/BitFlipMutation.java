package ga.mutation;

import java.util.Random;
import ga.core.Chromosome;
import ga.core.BinaryChromosome;

public class BitFlipMutation implements MutationStrategy {
    @Override
    public boolean supports(Chromosome chromosome) {
        return chromosome instanceof BinaryChromosome;
    }

    @Override
    public Chromosome mutate(Chromosome chromosome, double pm, Random random) {
        requireSupports(chromosome);
        // Clone the genes to avoid modifying the original chromosome as it might be reused across different generations
        BinaryChromosome mutatedChromosome = (BinaryChromosome) chromosome.copy();

        // Iterate through each gene in the chromosome
        for (int i = 0; i < mutatedChromosome.length(); i++) {
            // Apply mutation with probability pm
            if (random.nextDouble() < pm) {
                // Flip the bit at index i
                mutatedChromosome.flip(i);
            }
        }

        return mutatedChromosome;
    }
}