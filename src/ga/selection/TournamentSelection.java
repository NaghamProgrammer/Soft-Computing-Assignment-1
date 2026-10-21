package ga.selection;

import ga.core.Chromosome;
import java.util.List;
import java.util.Random;

public class TournamentSelection implements SelectionStrategy {
    //size of chromosome that will be selected 
    private final int tournamentSize;
    private final Random random = new Random();

    public TournamentSelection() {
        this.tournamentSize = 3;
    }

    public TournamentSelection(int tournamentSize) {
        this.tournamentSize = tournamentSize;
    }

    @Override
    public Chromosome select(List<Chromosome> population) {
        Chromosome best = null;
       //select random number in range ( 0 ,population_size-1 ) then check quality
        for (int i = 0; i < this.tournamentSize; i++) {
            int randomIndex = random.nextInt(population.size());
            Chromosome competitor = population.get(randomIndex);

            if (best == null || competitor.getQuality() > best.getQuality()) {
                best = competitor;
            }
        }

        return best;
    }
}