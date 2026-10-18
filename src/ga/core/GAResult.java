package ga.core;

import java.util.Collections;
import java.util.List;

//Outcome of a GA run.
public final class GAResult {

    private final Chromosome bestSolution;
    private final boolean bestIsFeasible;
    private final List<Double> bestFitnessHistory;
    private final Population finalPopulation;
    private final int iterations;
    private final long elapsedMillis;

    public GAResult(Chromosome bestSolution, boolean bestIsFeasible, List<Double> bestFitnessHistory,
                    Population finalPopulation, int iterations, long elapsedMillis) {
        this.bestSolution = bestSolution;
        this.bestIsFeasible = bestIsFeasible;
        this.bestFitnessHistory = Collections.unmodifiableList(bestFitnessHistory);
        this.finalPopulation = finalPopulation;
        this.iterations = iterations;
        this.elapsedMillis = elapsedMillis;
    }

    //Best FEASIBLE chromosome found during the whole run; if no feasible chromosome was ever found, the best penalised one
    public Chromosome getBestSolution() { return bestSolution; }

    public boolean isBestFeasible() { return bestIsFeasible; }

    public double getBestFitness() { return bestSolution.getRawFitness(); }

    //Best feasible raw fitness found so far, index 0 = initial population, index i = after iteration i.
    public List<Double> getBestFitnessHistory() { return bestFitnessHistory; }

    public Population getFinalPopulation() { return finalPopulation; }

    public int getIterations() { return iterations; }

    public long getElapsedMillis() { return elapsedMillis; }

    @Override
    public String toString() {
        return "GAResult{bestFitness=" + getBestFitness() + ", feasible=" + bestIsFeasible + ", iterations=" + iterations + "}";
    }
}