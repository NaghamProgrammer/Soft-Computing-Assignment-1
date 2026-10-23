package ga.crossover;

import ga.core.Chromosome;
import ga.core.IntegerChromosome;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class OrderCrossover implements CrossoverStrategy {

    private final Random random = new Random();

    @Override
    public boolean supports(Chromosome chromosome) {
        if (!(chromosome instanceof IntegerChromosome)) {
            return false;
        }

        Set<Object> uniqueGenes = new HashSet<>();
        IntegerChromosome integerChromosome = (IntegerChromosome) chromosome;

        for (int i = 0; i < integerChromosome.length(); i++) {
            if (!uniqueGenes.add(integerChromosome.getGene(i))) {
                return false; 
            }
        }

        return true;
    }

    @Override
    public List<Chromosome> crossover(Chromosome parent1, Chromosome parent2) {

        if (!supports(parent1) || !supports(parent2)) {
            throw new IllegalArgumentException("OrderCrossover requires valid Integer/Permutation Chromosomes without duplicate genes.");
        }

        //lenght=8
        int length = parent1.length();

        Chromosome child1 = parent1.copy();
        Chromosome child2 = parent2.copy();
        //p1=4,p2=2
        int p1 = random.nextInt(length);
        int p2 = random.nextInt(length);
        //start=min(4,2)=2   ,   end=max(4,2)=24
        int start = Math.min(p1, p2);
        int end = Math.max(p1, p2);

        applyOX(parent1, parent2, child1, start, end, length);
        applyOX(parent2, parent1, child2, start, end, length);

        return Arrays.asList(child1, child2);
    }

    private void applyOX(Chromosome p1, Chromosome p2, Chromosome child, int start, int end, int length) {
        //to avoid a chromosome to be repeated
        Set<Object> copiedGenes = new HashSet<>();

        for (int i = start; i <= end; i++) {
            child.setGeneFrom(i, p1, i);
            copiedGenes.add(((IntegerChromosome) p1).getGene(i));
        }

        int currentChildIdx = (end + 1) % length;
        int currentP2Idx = (end + 1) % length;

        for (int count = 0; count < length; count++) {
            Object geneFromP2 = ((IntegerChromosome) p2).getGene(currentP2Idx);

            if (!copiedGenes.contains(geneFromP2)) {
                ((IntegerChromosome) child).setGene(currentChildIdx, geneFromP2);
                currentChildIdx = (currentChildIdx + 1) % length;
            }

            currentP2Idx = (currentP2Idx + 1) % length;
        }
        //------- test --------
        //idx=[0,1,2,3,4,5,6,7]
        //p1 =[1,2,3,4,5,6,7,8]
        //p2 =[8,7,6,5,4,3,2,1]

        //------ result -------
        //ch1=[7,6,3,4,5,2,1,8]
        //ch2=[2,3,6,5,4,7,8,1]
    }
}