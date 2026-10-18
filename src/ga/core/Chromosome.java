package ga.core;


public abstract class Chromosome {

    private boolean evaluated = false;                          //Has the chromosome's fitness and feasibility been calculated?
    private boolean feasible = true;                            //Does the chromosome satisfy the constraints?
    //NaN - Not a Number: It is used here to indicate that the fitness value has not yet been calculated
    private double rawFitness = Double.NaN;                     //The original value returned by the problem's fitness function without infeasibility penalty applied yet
    private double penalizedFitness = Double.NaN;               //The value after applying the infeasibility penalty if there is
    private double violation = 0.0;                             //How much the constraints are violated
    private double quality = Double.NEGATIVE_INFINITY;          //A variable that's there so it flips the direction of the score so that, regardless of the problem type, a higher quality always means a better solution
    //We store both fitness and quality to make the toolbox supports both minimization and maximization problems


    //Number of genes
    public abstract int length();

    //Creates a copy of the chromosome.
    //This is essential in genetic algorithms because crossover and mutation should not accidentally modify the original parents when producing offspring
    public abstract Chromosome copy();

    public abstract void swapGenes(int i, int j);

    //Lets crossover operators be written once for all representations.
    //IllegalArgumentException if source is of a different representation
    public abstract void setGeneFrom(int index, Chromosome source, int sourceIndex);

    public abstract String genesToString();

    public final boolean isEvaluated() {
        return evaluated;
    }

    public final void markEvaluated(double rawFitness, boolean feasible, double violation,
                                    double penalizedFitness, boolean minimize) {
        this.rawFitness = rawFitness;
        this.feasible = feasible;
        this.violation = violation;
        this.penalizedFitness = penalizedFitness;
        this.quality = minimize ? -penalizedFitness : penalizedFitness;
        this.evaluated = true;
    }

    protected final void invalidate() {
        evaluated = false;
    }

    protected final void copyEvaluationTo(Chromosome target) {
        target.evaluated = this.evaluated;
        target.feasible = this.feasible;
        target.rawFitness = this.rawFitness;
        target.penalizedFitness = this.penalizedFitness;
        target.violation = this.violation;
        target.quality = this.quality;
    }

    private void requireEvaluated() {
        if (!evaluated) {
            throw new IllegalStateException("Chromosome has not been evaluated (or was modified since)");
        }
    }

    public final boolean isFeasible() {
        requireEvaluated();
        return feasible;
    }

    public final double getRawFitness() {
        requireEvaluated();
        return rawFitness;
    }

    public final double getPenalizedFitness() {
        requireEvaluated();
        return penalizedFitness;
    }

    public final double getViolation() {
        requireEvaluated();
        return violation;
    }

    //Higher is better, regardless of minimisation / maximisation
    public final double getQuality() {
        requireEvaluated();
        return quality;
    }

    //So user can't copy a chromosom type in an incompatible type e.g integer into binary
    protected static <T extends Chromosome> T castSource(Chromosome other, Class<T> type) {
        if (!type.isInstance(other)) {
            throw new IllegalArgumentException("Expected " + type.getSimpleName() + " but got "
                    + (other == null ? "null" : other.getClass().getSimpleName()));
        }
        return type.cast(other);
    }

    @Override
    public String toString() {
        String s = getClass().getSimpleName() + genesToString();
        if (evaluated) {
            s += " [raw=" + rawFitness + ", feasible=" + feasible + ", penalized=" + penalizedFitness + "]";
        }
        return s;
    }
}