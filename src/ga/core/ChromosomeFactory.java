package ga.core;

import java.util.Random;
import java.util.function.Function;

//create random chromosomes without making the Population class know how each chromosome representation is constructed
public interface ChromosomeFactory {

    //Creates one random chromosome
    Chromosome create(Random rng);

    //Representation produced by this factory, used by OperatorCompatibilityValidator
    Class<? extends Chromosome> getChromosomeType();

    //readymade factories

    static ChromosomeFactory binary(int length) {
        return new Simple(BinaryChromosome.class, rng -> BinaryChromosome.random(length, rng));
    }

    static ChromosomeFactory integer(int length, int lowerBound, int upperBound) {
        return new Simple(IntegerChromosome.class, rng -> IntegerChromosome.random(length, lowerBound, upperBound, rng));
    }

    //Random permutations of [firstValue , firstValue + length - 1] (integer)
    static ChromosomeFactory permutation(int length, int firstValue) {
        return new Simple(IntegerChromosome.class, rng -> IntegerChromosome.randomPermutation(length, firstValue, rng));
    }

    static ChromosomeFactory floating(int length, double lowerBound, double upperBound) {
        return new Simple(FloatChromosome.class, rng -> FloatChromosome.random(length, lowerBound, upperBound, rng));
    }


    final class Simple implements ChromosomeFactory {
        private final Class<? extends Chromosome> type;
        private final Function<Random, Chromosome> generator;

        public Simple(Class<? extends Chromosome> type, Function<Random, Chromosome> generator) {
            this.type = type;
            this.generator = generator;
        }

        @Override
        public Chromosome create(Random rng) {
            return generator.apply(rng);
        }

        @Override
        public Class<? extends Chromosome> getChromosomeType() {
            return type;
        }
    }
}