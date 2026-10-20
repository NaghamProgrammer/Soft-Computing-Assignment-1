package ga.problem;

import ga.core.Chromosome;

public interface FeasibilityChecker{

    boolean isFeasible(Chromosome chromosome);

    default double violationDegree(Chromosome chromosome){
        return isFeasible(chromosome) ? 0 : 1.0;
    }

}