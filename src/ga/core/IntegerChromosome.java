package ga.core;

import java.util.Arrays;
import java.util.Random;

//Chromosome of integer genes, each within [lowerBound, upperBound] (inclusive), bounds are useful for uniform mutation.
//Also used for permutations

public class IntegerChromosome extends Chromosome {

    private final int[] genes;
    private final int lowerBound;
    private final int upperBound;

    public IntegerChromosome(int[] genes, int lowerBound, int upperBound) {
        if (genes == null || genes.length == 0) throw new IllegalArgumentException("genes must be non-empty");
        if (lowerBound > upperBound) throw new IllegalArgumentException("lowerBound > upperBound");
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.genes = genes.clone();
        for (int g : this.genes) checkBounds(g);
    }

    //Random genes uniformly made from [lowerBound, upperBound]
    public static IntegerChromosome random(int length, int lowerBound, int upperBound, Random rng) {
        if (length <= 0) throw new IllegalArgumentException("length must be > 0");
        int[] g = new int[length];
        int range = upperBound - lowerBound + 1;
        for (int i = 0; i < length; i++) g[i] = lowerBound + rng.nextInt(range);
        return new IntegerChromosome(g, lowerBound, upperBound);
    }

    public static IntegerChromosome randomPermutation(int length, int firstValue, Random rng) {
        if (length <= 0) throw new IllegalArgumentException("length must be > 0");
        int[] g = new int[length];
        for (int i = 0; i < length; i++) g[i] = firstValue + i;
        for (int i = length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int t = g[i];
            g[i] = g[j];
            g[j] = t;
        }
        return new IntegerChromosome(g, firstValue, firstValue + length - 1);
    }

    private void checkBounds(int value) {
        if (value < lowerBound || value > upperBound) {
            throw new IllegalArgumentException("Gene value " + value + " outside [" + lowerBound + ", " + upperBound + "]");
        }
    }

    @Override
    public int length() {
        return genes.length;
    }

    public int getLowerBound() {
        return lowerBound;
    }

    public int getUpperBound() {
        return upperBound;
    }

    public int getGene(int i) {
        return genes[i];
    }

    //IllegalArgumentException if value is outside the bounds
    public void setGene(int i, int value) {
        checkBounds(value);
        genes[i] = value;
        invalidate();
    }

    //Returns a copy of the genes
    public int[] getGenes() {
        return genes.clone();
    }

    public void setGenes(int[] newGenes) {
        if (newGenes == null || newGenes.length != genes.length) {
            throw new IllegalArgumentException("newGenes must have length " + genes.length);
        }
        for (int g : newGenes) checkBounds(g);
        System.arraycopy(newGenes, 0, genes, 0, genes.length);
        invalidate();
    }


    public boolean hasDistinctGenes() {
        int[] sorted = genes.clone();
        Arrays.sort(sorted);
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i] == sorted[i - 1]) return false;
        }
        return true;
    }


    public boolean isPermutation() {
        long span = (long) upperBound - lowerBound + 1;
        return span == genes.length && hasDistinctGenes();
    }

    @Override
    public void swapGenes(int i, int j) {
        int t = genes[i];
        genes[i] = genes[j];
        genes[j] = t;
        invalidate();
    }

    @Override
    public void setGeneFrom(int index, Chromosome source, int sourceIndex) {
        IntegerChromosome src = castSource(source, IntegerChromosome.class);
        int v = src.genes[sourceIndex];
        checkBounds(v);
        genes[index] = v;
        invalidate();
    }

    @Override
    public IntegerChromosome copy() {
        IntegerChromosome c = new IntegerChromosome(genes, lowerBound, upperBound);
        copyEvaluationTo(c);
        return c;
    }

    @Override
    public String genesToString() {
        return Arrays.toString(genes);
    }
}