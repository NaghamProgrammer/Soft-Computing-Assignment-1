package ga.mutation;

import java.util.Random;

// Stub
class Chromosome {}

public interface MutationStrategy {
    // Determines if this mutation strategy can be applied to the given chromosome
    boolean supports(Chromosome chromosome);

    // Applies the mutation strategy to the given chromosome and returns a new mutated chromosome
    Chromosome mutate(Chromosome chromosome, double pm, Random random);

    // Runtime check to guard against unsupported chromosome types
    default void requireSupports(Chromosome chromosome) {
        if (!supports(chromosome)) {
            throw new IllegalArgumentException(chromosome.getClass().getSimpleName() + " is not supported by " + this.getClass().getSimpleName());
        }
    }
}
