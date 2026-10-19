
package ga.infeasible;

public class PenaltyHandler implements InfeasibilityHandler {

    private final double penaltyFactor;

    public PenaltyHandler(double penaltyFactor) {
        if(!(penaltyFactor > 0) || Double.isInfinite(penaltyFactor)){
            throw new IllegalArgumentException("Penalty factor must be positive and finite");
        }
        this.penaltyFactor = penaltyFactor;
    }

    @Override
    public double adjust(double fitness, double violation, boolean min) {

        if (Double.isNaN(violation)||Double.isInfinite(violation) ||violation< 0) {
            throw new IllegalArgumentException("violation must be a finite number >= 0");
        }
        if(violation ==0){
            return fitness;
        }

        double penalty = violation * penaltyFactor;
        return min ? fitness + penalty : fitness - penalty;
    }
}
