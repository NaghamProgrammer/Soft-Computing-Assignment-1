package ga.core;

import ga.crossover.CrossoverStrategy;
import ga.infeasible.InfeasibilityHandler;
import ga.mutation.MutationStrategy;
import ga.problem.FeasibilityChecker;
import ga.problem.FitnessFunction;
import ga.replacement.ReplacementStrategy;
import ga.selection.SelectionStrategy;


public final class GAConfig {

    public static final int DEFAULT_POP_SIZE = 100;
    public static final double DEFAULT_CROSSOVER_PROBABILITY = 0.9;
    public static final double DEFAULT_MUTATION_PROBABILITY = 0.05;
    public static final int DEFAULT_MAX_ITERATIONS = 500;
    public static final int DEFAULT_ELITE_COUNT = 1;

    //Hyperparameters
    private final int popSize;
    private final double crossoverProbability;
    private final double mutationProbability;
    private final int maxIterations;
    private final int offspringCount;
    private final int eliteCount;
    private final boolean minimize;
    private final Long seed;

    //Problem
    private final ChromosomeFactory chromosomeFactory;
    private final FitnessFunction fitnessFunction;
    private final FeasibilityChecker feasibilityChecker;
    private final InfeasibilityHandler infeasibilityHandler;

    //Operators
    private final SelectionStrategy selection;
    private final CrossoverStrategy crossover;
    private final MutationStrategy mutation;
    private final ReplacementStrategy replacement;

    private GAConfig(Builder b) {
        this.popSize = b.popSize;
        this.crossoverProbability = b.crossoverProbability;
        this.mutationProbability = b.mutationProbability;
        this.maxIterations = b.maxIterations;
        this.offspringCount = b.offspringCount > 0 ? b.offspringCount : b.popSize;
        this.eliteCount = b.eliteCount;
        this.minimize = b.minimize;
        this.seed = b.seed;
        this.chromosomeFactory = b.chromosomeFactory;
        this.fitnessFunction = b.fitnessFunction;
        this.feasibilityChecker = b.feasibilityChecker;
        this.infeasibilityHandler = b.infeasibilityHandler;
        this.selection = b.selection;
        this.crossover = b.crossover;
        this.mutation = b.mutation;
        this.replacement = b.replacement;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getPopSize() { return popSize; }
    public double getCrossoverProbability() { return crossoverProbability; }
    public double getMutationProbability() { return mutationProbability; }
    public int getMaxIterations() { return maxIterations; }
    public int getOffspringCount() { return offspringCount; }
    public int getEliteCount() { return eliteCount; }
    public boolean isMinimize() { return minimize; }
    public Long getSeed() { return seed; }
    public ChromosomeFactory getChromosomeFactory() { return chromosomeFactory; }
    public FitnessFunction getFitnessFunction() { return fitnessFunction; }
    public FeasibilityChecker getFeasibilityChecker() { return feasibilityChecker; }
    public InfeasibilityHandler getInfeasibilityHandler() { return infeasibilityHandler; }
    public SelectionStrategy getSelection() { return selection; }
    public CrossoverStrategy getCrossover() { return crossover; }
    public MutationStrategy getMutation() { return mutation; }
    public ReplacementStrategy getReplacement() { return replacement; }

    //builder

    public static final class Builder {
        private int popSize = DEFAULT_POP_SIZE;
        private double crossoverProbability = DEFAULT_CROSSOVER_PROBABILITY;
        private double mutationProbability = DEFAULT_MUTATION_PROBABILITY;
        private int maxIterations = DEFAULT_MAX_ITERATIONS;
        private int offspringCount = -1;
        private int eliteCount = DEFAULT_ELITE_COUNT;
        private boolean minimize = true;
        private Long seed = null;
        private ChromosomeFactory chromosomeFactory;
        private FitnessFunction fitnessFunction;
        private FeasibilityChecker feasibilityChecker;
        private InfeasibilityHandler infeasibilityHandler;
        private SelectionStrategy selection;
        private CrossoverStrategy crossover;
        private MutationStrategy mutation;
        private ReplacementStrategy replacement;

        private Builder() { }

        public Builder popSize(int v) {
            if (v < 2) throw new IllegalArgumentException("popSize must be >= 2");
            this.popSize = v;
            return this;
        }

        public Builder crossoverProbability(double v) {
            checkProbability(v, "crossoverProbability");
            this.crossoverProbability = v;
            return this;
        }

        public Builder mutationProbability(double v) {
            checkProbability(v, "mutationProbability");
            this.mutationProbability = v;
            return this;
        }

        public Builder maxIterations(int v) {
            if (v < 1) throw new IllegalArgumentException("maxIterations must be >= 1");
            this.maxIterations = v;
            return this;
        }

        //Offspring per iteration, default is popSize
        public Builder offspringCount(int v) {
            if (v < 1) throw new IllegalArgumentException("offspringCount must be >= 1");
            this.offspringCount = v;
            return this;
        }

        public Builder eliteCount(int v) {
            if (v < 0) throw new IllegalArgumentException("eliteCount must be >= 0");
            this.eliteCount = v;
            return this;
        }

        //true (default) = lower fitness is better, false = higher fitness is better
        public Builder minimize(boolean v) {
            this.minimize = v;
            return this;
        }

        public Builder seed(long v) {
            this.seed = v;
            return this;
        }

        public Builder chromosomeFactory(ChromosomeFactory v) { this.chromosomeFactory = v; return this; }
        public Builder fitnessFunction(FitnessFunction v) { this.fitnessFunction = v; return this; }
        public Builder feasibilityChecker(FeasibilityChecker v) { this.feasibilityChecker = v; return this; }
        public Builder infeasibilityHandler(InfeasibilityHandler v) { this.infeasibilityHandler = v; return this; }

        public Builder selection(SelectionStrategy v) { this.selection = v; return this; }
        public Builder crossover(CrossoverStrategy v) { this.crossover = v; return this; }
        public Builder mutation(MutationStrategy v) { this.mutation = v; return this; }
        public Builder replacement(ReplacementStrategy v) { this.replacement = v; return this; }


        public GAConfig build() {
            return new GAConfig(this);
        }

        private static void checkProbability(double v, String name) {
            if (Double.isNaN(v) || v < 0.0 || v > 1.0) {
                throw new IllegalArgumentException(name + " must be in [0, 1] but was " + v);
            }
        }
    }
}
