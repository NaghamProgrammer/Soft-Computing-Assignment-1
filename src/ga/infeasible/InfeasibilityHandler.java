package ga.infeasible;

public interface InfeasibilityHandler {

    double adjust(double fitness, double violation ,boolean min);


}
