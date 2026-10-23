package ga.core;

import ga.problem.FeasibilityChecker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;



//  Per iteration:
//    select parents -> (crossover with prob Pc) -> check feasibility + penalise
//    -> mutation (strategy applies Pm) -> re-check feasibility + penalise if modified
//    -> replacement -> elitism -> best-so-far update.
//
//  "Check feasibility + penalise" is to evaluate(Chromosome), it computes the raw fitness,
//  asks the FeasibilityChecker, and if infeasible asks the InfeasibilityHandler for the penalised
//  fitness. It is always computed from the chromosome's CURRENT genes, so a chromosome that was
//  infeasible after crossover but repaired by mutation carries no penalty afterwards.



public class GeneticAlgorithm {

    private final GAConfig config;

    private Chromosome bestFeasible;   //best feasible chromosome seen so far (a copy)
    private Chromosome bestOverall;    //best chromosome by quality seen so far (a copy)

    public GeneticAlgorithm(GAConfig config) {
        this.config = config;
    }

    public GAResult run() {
        OperatorCompatibilityValidator.validate(config);

        long start = System.currentTimeMillis();
        Random rng = config.getSeed() != null ? new Random(config.getSeed()) : new Random();
        bestFeasible = null;
        bestOverall = null;

        //initial population
        Population population = Population.generate(config.getChromosomeFactory(), config.getPopSize(), rng);
        for (Chromosome c : population) evaluateIfStale(c);
        updateBest(population.getMembers());

        List<Double> history = new ArrayList<>();
        history.add(currentBestFeasibleFitness());

        //main loop
        for (int iter = 1; iter <= config.getMaxIterations(); iter++) {
            List<Chromosome> offspring = generateOffspring(population, rng);

            Population next = config.getReplacement().replace(population, offspring.toArray(new Chromosome[0])); 
            if (next == null || next.size() != config.getPopSize()) {
                throw new IllegalStateException("ReplacementStrategy must return a population of size " + config.getPopSize() + " but returned " + (next == null ? "null" : String.valueOf(next.size())));
            }
            for (Chromosome c : next) evaluateIfStale(c);

            applyElitism(population, next);
            updateBest(offspring);
            updateBest(next.getMembers());
            population = next;

            history.add(currentBestFeasibleFitness());
        }

        Chromosome best = bestFeasible != null ? bestFeasible : bestOverall;
        return new GAResult(best, bestFeasible != null, history, population,
                config.getMaxIterations(), System.currentTimeMillis() - start);
    }

    //offspring generation

    private List<Chromosome> generateOffspring(Population population, Random rng) {
        int target = config.getOffspringCount();
        List<Chromosome> offspring = new ArrayList<>(target + 1);

        while (offspring.size() < target) {
                //selection only receives the list of members (the strategies keep their own Random)
                Chromosome p1 = config.getSelection().select(population.getMembers());
                Chromosome p2 = config.getSelection().select(population.getMembers());
            
            
                Chromosome[] children;
                if (rng.nextDouble() < config.getCrossoverProbability()) {
                    //crossover returns a List, so it is checked and converted to an array for the loops below
                    List<Chromosome> produced = config.getCrossover().crossover(p1, p2);
                    if (produced == null || produced.isEmpty()) {
                        throw new IllegalStateException("CrossoverStrategy returned no offspring");
                    }
                children = produced.toArray(new Chromosome[0]);
                //feasibility check + penalty right after crossover
                for (Chromosome child : children) evaluateIfStale(child);
            } else {
                //no crossover: offspring are copies (they keep the parents' evaluation)
                children = new Chromosome[]{p1.copy(), p2.copy()};
            }

            for (Chromosome child : children) {
                if (offspring.size() >= target) break;
                //The mutation decides gene-by-gene using Pm and RETURNS the mutated chromosome, so the returned one must be used
                Chromosome mutated = config.getMutation().mutate(child, config.getMutationProbability(), rng);
                //re-check feasibility only if mutation actually changed the chromosome (a changed one is no longer evaluated)
                evaluateIfStale(mutated);
                offspring.add(mutated);
            }
        }
        return offspring;
    }

    //evaluation

    private void evaluateIfStale(Chromosome c) {
        if (!c.isEvaluated()) evaluate(c);
    }

    //fitness evaluation + feasibility check + penalty
    private void evaluate(Chromosome c) {
        boolean minimize = config.isMinimize();

        double raw = config.getFitnessFunction().evaluateFitness(c);
        if (Double.isNaN(raw) || Double.isInfinite(raw)) {
            throw new IllegalStateException("FitnessFunction returned an infinite value for " + c);
        }

        FeasibilityChecker checker = config.getFeasibilityChecker();
        boolean feasible = checker == null || checker.isFeasible(c);

        double violation = 0.0;
        double penalized = raw;
        if (!feasible) {
            violation = Math.max(0.0, checker.violationDegree(c));
            penalized = config.getInfeasibilityHandler().adjust(raw, violation, minimize);
            boolean improved = minimize ? penalized < raw : penalized > raw;
            if (Double.isNaN(penalized) || improved) {
                throw new IllegalStateException("InfeasibilityHandler must make an infeasible solution worse, " + "but raw=" + raw + " became " + penalized + " (minimize=" + minimize + ")");
            }
        }
        c.markEvaluated(raw, feasible, violation, penalized, minimize);
    }

    //elitism / best tracking

    //Re-inserts the best individuals of the old population if replacement lost them, by overwriting the worst members of the new population.
    private void applyElitism(Population old, Population next) {
        int k = Math.min(config.getEliteCount(), old.size());
        if (k == 0) return;

        List<Chromosome> elites = old.sortedByQualityDescending().subList(0, k);
        for (Chromosome elite : elites) {
            int worst = next.indexOfWorst();
            if (elite.getQuality() > next.get(worst).getQuality() && !containsEquivalent(next, elite)) {
                next.set(worst, elite.copy());
            }
        }
    }

    private static boolean containsEquivalent(Population pop, Chromosome c) {
        String genes = c.genesToString();
        for (Chromosome m : pop) {
            if (m.getQuality() == c.getQuality() && m.genesToString().equals(genes)) return true;
        }
        return false;
    }

    private void updateBest(List<Chromosome> candidates) {
        for (Chromosome c : candidates) {
            if (bestOverall == null || c.getQuality() > bestOverall.getQuality()) {
                bestOverall = c.copy();
            }
            if (c.isFeasible() && (bestFeasible == null || c.getQuality() > bestFeasible.getQuality())) {
                bestFeasible = c.copy();
            }
        }
    }

    private double currentBestFeasibleFitness() {
        return bestFeasible == null ? Double.NaN : bestFeasible.getRawFitness();
    }
}