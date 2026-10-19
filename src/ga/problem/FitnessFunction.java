package ga.problem;

import ga.core.Chromosome;

public interface FitnessFunction {
    double evaluateFitness(Chromosome chromosome);
}