package cvrp;

import ga.core.Chromosome;
import java.util.List;

public class CVRPFitness {

    private final CVRPInstance instance;
    private final CVRPDecoder decoder;
    private final double penaltyFactor;

    public CVRPFitness(CVRPInstance instance, CVRPDecoder decoder, double penaltyFactor) {
        this.instance = instance;
        this.decoder = decoder;
        this.penaltyFactor = penaltyFactor;
    }

    public CVRPFitness(CVRPInstance instance, CVRPDecoder decoder) {
        this(instance, decoder, 100.0);
    }


    public void evaluate(Chromosome chromosome) {
        List<List<Integer>> routes = decoder.decode(chromosome);

        double totalDistance = 0.0;
        double totalCapacityViolation = 0.0;
        
        for (List<Integer> route : routes) {
            if (route.isEmpty()) continue;

            double routeLoad = 0.0;
            int lastNode = 0; 

            for (int customer : route) {
                totalDistance += instance.getDistance(lastNode, customer);
                routeLoad += instance.getDemand(customer);
                lastNode = customer;
            }

            totalDistance += instance.getDistance(lastNode, 0);

            if (routeLoad > instance.getCapacity()) {
                totalCapacityViolation += (routeLoad - instance.getCapacity());
            }
        }

        double penalty = totalCapacityViolation * penaltyFactor;
        double penalizedFitness = totalDistance + penalty;
        boolean isFeasible = (totalCapacityViolation == 0.0);

        chromosome.markEvaluated(totalDistance, isFeasible, totalCapacityViolation, penalizedFitness, true);
    }
}