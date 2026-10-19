package ga.mutation;

import java.util.Random;
import ga.core.Chromosome;
import ga.core.IntegerChromosome;
import ga.core.FloatChromosome;


public class UniformMutation implements MutationStrategy {
    @Override
    public boolean supports(Chromosome chromosome) {
        return chromosome instanceof IntegerChromosome || chromosome instanceof FloatChromosome;
    }

    @Override
    public Chromosome mutate(Chromosome chromosome, double pm, Random random) {
        requireSupports(chromosome);
        // Create a copy of the chromosome to avoid modifying the original
        Chromosome mutatedChromosome = chromosome.copy();

        // Iterate through each gene in the chromosome and apply mutation with probability pm
        for (int i = 0; i < mutatedChromosome.length(); i++) {
            if (random.nextDouble() < pm) {
                double r1 = random.nextDouble();  // Left if it's less than or equal to 0.5, right if it's greater than 0.5

                if (mutatedChromosome instanceof IntegerChromosome) {
                    IntegerChromosome intChromosome = (IntegerChromosome) mutatedChromosome;

                    if (r1 <= 0.5) {
                        // Mutate towards the lower bound
                        int currentGene = intChromosome.getGene(i);
                        int lowerBound = intChromosome.getLowerBound();
                        int delta = currentGene - lowerBound;
                        if (delta > 0) {
                            int r2 = random.nextInt(delta + 1);
                            currentGene -= r2;
                            intChromosome.setGene(i, currentGene);
                        }
                    } else {
                        // Mutate towards the upper bound
                        int currentGene = intChromosome.getGene(i);
                        int upperBound = intChromosome.getUpperBound();
                        int delta = upperBound - currentGene;
                        if (delta > 0) {
                            int r2 = random.nextInt(delta + 1);
                            currentGene += r2;
                            intChromosome.setGene(i, currentGene);
                        }
                    }
                } else if (mutatedChromosome instanceof FloatChromosome) {
                    FloatChromosome floatChromosome = (FloatChromosome) mutatedChromosome;

                    if (r1 <= 0.5) {
                        // Mutate towards the lower bound
                        double currentGene = floatChromosome.getGene(i);
                        double lowerBound = floatChromosome.getLowerBound();
                        double delta = currentGene - lowerBound;
                        if (delta > 0) {
                            double r2 = random.nextDouble() * delta;
                            currentGene -= r2;
                            floatChromosome.setGene(i, currentGene);
                        }
                    } else {
                        // Mutate towards the upper bound
                        double currentGene = floatChromosome.getGene(i);
                        double upperBound = floatChromosome.getUpperBound();
                        double delta = upperBound - currentGene;
                        if (delta > 0) {
                            double r2 = random.nextDouble() * delta;
                            currentGene += r2;
                            floatChromosome.setGene(i, currentGene);
                        }
                    }
                }
            }
        }

        return mutatedChromosome;
    }
}