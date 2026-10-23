package ga.crossover;

import ga.core.Chromosome;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MultiPointCrossover implements CrossoverStrategy {

    private final int numPoints;
    private final Random random = new Random();

    public MultiPointCrossover() {
        this.numPoints = 2;
    }

    public MultiPointCrossover(int numPoints) {
        if (numPoints < 1) {
            throw new IllegalArgumentException("Number of crossover points must be at least 1");
        }
        this.numPoints = numPoints;
    }

    @Override
    public boolean supports(Chromosome chromosome) {
        return chromosome != null;
    }

    @Override
    public List<Chromosome> crossover(Chromosome parent1, Chromosome parent2) {

        if (!supports(parent1) || !supports(parent2)) {
            throw new IllegalArgumentException("MultiPointCrossover does not support null or invalid chromosomes.");
        }

        //lenght=6
        int length = parent1.length();

        Chromosome child1 = parent1.copy();
        Chromosome child2 = parent2.copy();

        int[] points = new int[numPoints]; //points==[,]

        for (int i = 0; i < numPoints; i++) {
            points[i] = random.nextInt(length); //points=[4,2]
        }
        Arrays.sort(points); //points=[2,4]

        boolean swap = false;
        int pointIndex = 0;

        for (int i = 0; i < length; i++) {
            while (pointIndex < numPoints && i == points[pointIndex]) {
                swap = !swap;
                pointIndex++;
            }

            if (!swap) {
                child1.setGeneFrom(i, parent1, i);
                child2.setGeneFrom(i, parent2, i);
            } else {
                child1.setGeneFrom(i, parent2, i);
                child2.setGeneFrom(i, parent1, i);
            }
        }

        //------- test --------
        //swap=[F,F,T,T,F,F]
        //PointIdx=[0,0,1,1,2]
        //P1=[1,1,1,1,1,1]
        //P2=[0,0,0,0,0,0]
        
        //------ result -------
        //ch1=[1,1,0,0,1,1]
        //ch2=[0,0,1,1,0,0]

        return Arrays.asList(child1, child2);
    }
}