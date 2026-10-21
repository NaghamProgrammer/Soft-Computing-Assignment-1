package cvrp;

import ga.core.Chromosome;
import ga.problem.FeasibilityChecker;
import java.util.List;

public class CVRPFeasibility implements FeasibilityChecker {

    private CVRPDecoder decoder;
    private int capacity;

    public CVRPFeasibility(CVRPDecoder decoder) {
        this.decoder = decoder;
        this.capacity = decoder.getInstance().getVehicleCapacity();
    }

    // A chromosome is feasible if every decoded route's total demand <= vehicle capacity.
    @Override
    public boolean isFeasible(Chromosome c) {
        return violationDegree(c) == 0.0;
    }

    // Violation degree = total excess demand summed over all routes (0 when feasible), so the penalty is proportional to how badly capacity is exceeded.
    @Override
    public double violationDegree(Chromosome c) {
        double excess = 0.0;
        for (List<Integer> route : decoder.decode(c)) {
            int demand = decoder.routeDemand(route);
            if (demand > capacity) {
                excess += demand - capacity;
            }
        }
        return excess;
    }
}