package ga.core;

import java.util.Arrays;
import java.util.Random;


public class FloatChromosome extends Chromosome {

    private final double[] genes;
    private final double lowerBound;
    private final double upperBound;

    public FloatChromosome(double[] genes, double lowerBound, double upperBound) {
        if (genes == null || genes.length == 0) throw new IllegalArgumentException("genes must be non-empty");
        if (Double.isNaN(lowerBound) || Double.isNaN(upperBound) || lowerBound > upperBound) {
            throw new IllegalArgumentException("invalid bounds");
        }
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.genes = genes.clone();
        for (double g : this.genes) checkBounds(g);
    }


    public static FloatChromosome random(int length, double lowerBound, double upperBound, Random rng) {
        if (length <= 0) throw new IllegalArgumentException("length must be > 0");
        double[] g = new double[length];
        for (int i = 0; i < length; i++) g[i] = lowerBound + rng.nextDouble() * (upperBound - lowerBound);
        return new FloatChromosome(g, lowerBound, upperBound);
    }

    private void checkBounds(double value) {
        if (Double.isNaN(value) || value < lowerBound || value > upperBound) {
            throw new IllegalArgumentException("Gene value " + value + " outside [" + lowerBound + ", " + upperBound + "]");
        }
    }

    @Override
    public int length() {
        return genes.length;
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public double getGene(int i) {
        return genes[i];
    }

    //IllegalArgumentException if value is NaN or outside the bounds
    public void setGene(int i, double value) {
        checkBounds(value);
        genes[i] = value;
        invalidate();
    }

    // Returns a copy of the genes
    public double[] getGenes() {
        return genes.clone();
    }

    public void setGenes(double[] newGenes) {
        if (newGenes == null || newGenes.length != genes.length) {
            throw new IllegalArgumentException("newGenes must have length " + genes.length);
        }
        for (double g : newGenes) checkBounds(g);
        System.arraycopy(newGenes, 0, genes, 0, genes.length);
        invalidate();
    }

    @Override
    public void swapGenes(int i, int j) {
        double t = genes[i];
        genes[i] = genes[j];
        genes[j] = t;
        invalidate();
    }

    @Override
    public void setGeneFrom(int index, Chromosome source, int sourceIndex) {
        FloatChromosome src = castSource(source, FloatChromosome.class);
        double v = src.genes[sourceIndex];
        checkBounds(v);
        genes[index] = v;
        invalidate();
    }

    @Override
    public FloatChromosome copy() {
        FloatChromosome c = new FloatChromosome(genes, lowerBound, upperBound);
        copyEvaluationTo(c);
        return c;
    }

    @Override
    public String genesToString() {
        return Arrays.toString(genes);
    }
}