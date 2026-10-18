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
        BinaryChromosome binaryChromosome = (BinaryChromosome) chromosome;
        // Clone the genes to avoid modifying the original chromosome as it might be reused across different generations
        boolean[] genes = binaryChromosome.getGenes().clone();

        // Flip each gene with probability pm
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < pm) {
                genes[i] = !genes[i];
            }
        }

        return new BinaryChromosome(genes);
    }
}