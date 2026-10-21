package ga.selection;

import ga.core.Chromosome;
import java.util.List;
import java.util.Random;

public class RouletteWheelSelection implements SelectionStrategy {

    private final Random random = new Random();

    @Override
    public Chromosome select(List<Chromosome> population) {
        
        //we search of any -ve values and turn it into +ve with saving the diff between numbers
        double minQuality = Double.MAX_VALUE;
        for (Chromosome chrom : population) {
            if (chrom.getQuality() < minQuality) {
                minQuality = chrom.getQuality();
            }
        }
       //the value that will be added to -ve numbers
        double offset = (minQuality < 0) ? Math.abs(minQuality) + 1e-6 : 0.0;

        //calculate the total fitness to make search the randval is <= total fitness
        double totalFitness = 0.0;
        for (Chromosome chrom : population) {
            totalFitness += (chrom.getQuality() + offset);
        }
        double randVal = random.nextDouble() * totalFitness;

        //select the parent randomly
        double cumulativeFitness = 0.0;
        for (Chromosome chrom : population) {
            cumulativeFitness += (chrom.getQuality() + offset);
            if (cumulativeFitness >= randVal) {
                return chrom;
            }
        }

        return population.get(population.size() - 1);
    }
}