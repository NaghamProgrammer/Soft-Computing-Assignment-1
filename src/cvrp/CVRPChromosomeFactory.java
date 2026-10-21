package cvrp;
import ga.core.Chromosome;
import ga.core.ChromosomeFactory;
import ga.core.IntegerChromosome;
import java.util.Random;


public class CVRPChromosomeFactory implements ChromosomeFactory {
    private final int length;
    private final int firstValue;

    public CVRPChromosomeFactory(CVRPDecoder decoder) {
        if (decoder == null) throw new IllegalArgumentException("decoder must not be null");
        this.length = decoder.getChromosomeLength();
        this.firstValue = decoder.getFirstGeneValue();
    }

    @Override
    public Chromosome create(Random rng) {
        return IntegerChromosome.randomPermutation(length, firstValue, rng);
    }

    @Override
    public Class<? extends Chromosome> getChromosomeType() {
        return IntegerChromosome.class;
    }
}