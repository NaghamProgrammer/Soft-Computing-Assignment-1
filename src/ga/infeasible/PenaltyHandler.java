
package ga.infeasible;

public class PenaltyHandler implements InfeasibilityHandler {

    private final double penaltyFactor;

    public PenaltyHandler(double penalty) {
        if(penalty <= 0){
            throw new IllegalArgumentException("Penalty factor must be positive");
        }
        this.penaltyFactor = penalty;
    }

    @Override
    public double adjust(double fitness, double violation, boolean min) {

        if(violation < 0){
            throw new IllegalArgumentException("violation must be positive or zero");
        }
        if(violation == 0.0){
            return fitness;
        }

        double penalty = violation * penaltyFactor;
        double adjusted;

        if(min){
            adjusted= fitness+penalty;
        }else{
            adjusted= fitness-penalty;
        }

        if((min && adjusted <= fitness) || (!min && adjusted >= fitness)){
            throw new IllegalArgumentException("Penalty must make fitness worse");
        }
        return adjusted;
    }
}
