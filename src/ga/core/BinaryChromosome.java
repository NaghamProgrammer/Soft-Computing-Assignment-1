package ga.core;

import java.util.Arrays;
import java.util.Random;


public class BinaryChromosome extends Chromosome {

    private final boolean[] genes;

    //All zero chromosome initialized user provides just length to the constructor
    public BinaryChromosome(int length) {
        if (length <= 0) throw new IllegalArgumentException("length must be > 0");
        this.genes = new boolean[length];
    }


    //User provides genes to the constructor
    public BinaryChromosome(boolean[] genes) {
        if (genes == null || genes.length == 0) throw new IllegalArgumentException("genes must be non-empty");
        this.genes = genes.clone();
    }

    public static BinaryChromosome random(int length, Random rng) {
        BinaryChromosome c = new BinaryChromosome(length);
        for (int i = 0; i < length; i++) c.genes[i] = rng.nextBoolean();
        return c;
    }

    @Override
    public int length() {
        return genes.length;
    }

    public boolean getGene(int i) {
        return genes[i];
    }

    public void setGene(int i, boolean value) {
        genes[i] = value;
        invalidate();
    }

    public void flip(int i) {
        genes[i] = !genes[i];
        invalidate();
    }

    //Returns a copy of the genes
    public boolean[] getGenes() {
        return genes.clone();
    }

    public void setGenes(boolean[] newGenes) {
        if (newGenes == null || newGenes.length != genes.length) {
            throw new IllegalArgumentException("newGenes must have length " + genes.length);
        }
        System.arraycopy(newGenes, 0, genes, 0, genes.length);
        invalidate();
    }

    @Override
    public void swapGenes(int i, int j) {
        boolean t = genes[i];
        genes[i] = genes[j];
        genes[j] = t;
        invalidate();
    }

    @Override
    public void setGeneFrom(int index, Chromosome source, int sourceIndex) {
        BinaryChromosome src = castSource(source, BinaryChromosome.class);
        genes[index] = src.genes[sourceIndex];
        invalidate();
    }

    @Override
    public BinaryChromosome copy() {
        BinaryChromosome c = new BinaryChromosome(genes);
        copyEvaluationTo(c);
        return c;
    }

    @Override
    public String genesToString() {
        StringBuilder sb = new StringBuilder("[");
        for (boolean g : genes) sb.append(g ? '1' : '0');
        return sb.append(']').toString();
    }
}