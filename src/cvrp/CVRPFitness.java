package cvrp;

import ga.core.Chromosome;
import ga.problem.FitnessFunction; 
import java.util.List;

public class CVRPFitness implements FitnessFunction { 

    private final CVRPInstance instance;
    private final CVRPDecoder decoder;

    public CVRPFitness(CVRPInstance instance, CVRPDecoder decoder) {
        this.instance = instance;
        this.decoder = decoder;
    }

    @Override
    public double evaluateFitness(Chromosome chromosome) {
        List<List<Integer>> routes = decoder.decode(chromosome);

        double totalDistance = 0.0;

        for (List<Integer> route : routes) {
            if (route.isEmpty()) continue;

            int lastNode = 0; 

            for (int customer : route) {
                totalDistance += instance.getDistance(lastNode, customer);
                lastNode = customer;
            }

            totalDistance += instance.getDistance(lastNode, 0);
        }

        return totalDistance;
    }
}