package cvrp;
import ga.core.ChromosomeFactory;
import ga.core.GAConfig;
import ga.core.GAResult;
import ga.core.GeneticAlgorithm;
import ga.crossover.OrderCrossover;
import ga.infeasible.PenaltyHandler;
import ga.mutation.SwapMutation;
import ga.problem.FitnessFunction;
import ga.replacement.GenerationalReplacement; 
import ga.selection.TournamentSelection;


public class Main {

    public static void main(String[] args) {

        
        CVRPInstance instance = createExampleInstance();
        CVRPDecoder decoder = new CVRPDecoder(instance);
        ChromosomeFactory factory = new CVRPChromosomeFactory(decoder);
        // CVRPFitness (teammate's class) does not implement FitnessFunction and has a void evaluate(),
        // so it is wrapped: evaluate() runs, then the raw distance it stored is returned to the GA.
        // The GA recomputes feasibility and the penalty itself and overwrites the stored values.
        CVRPFitness cvrpFitness = new CVRPFitness(instance, decoder);
        FitnessFunction fitness = c -> {
            cvrpFitness.evaluate(c);
            return c.getRawFitness();
        };
        CVRPFeasibility feasibility = new CVRPFeasibility(decoder);

        //GA configuration
        GAConfig config = GAConfig.builder()
                // hyperparameters
                .popSize(100)
                .crossoverProbability(GAConfig.DEFAULT_CROSSOVER_PROBABILITY)
                .mutationProbability(GAConfig.DEFAULT_MUTATION_PROBABILITY)
                .maxIterations(500)
                .minimize(true)// CVRP minimizes total distance
                // problem
                .chromosomeFactory(factory)
                .fitnessFunction(fitness)
                .feasibilityChecker(feasibility)
                .infeasibilityHandler(new PenaltyHandler(1000.0))
                // operators
                .selection(new TournamentSelection(3))
                .crossover(new OrderCrossover())
                .mutation(new SwapMutation())
                .replacement(new GenerationalReplacement())
                .build();

        //run and print
        GAResult result = new GeneticAlgorithm(config).run();

        new CVRPSolutionPrinter(decoder).print(result);
        System.out.println("Iterations: " + result.getIterations()
                + ", time: " + result.getElapsedMillis() + " ms");
    }

    
    private static CVRPInstance createExampleInstance() {
        int[][] distances = {
            {   0, 548, 776, 696, 582, 274, 502, 194, 308, 194, 536, 502, 388, 354, 468, 776, 662},
            { 548,   0, 684, 308, 194, 502, 730, 354, 696, 742, 1084, 594, 480, 674, 1016, 868, 1210},
            { 776, 684,   0, 992, 878, 502, 274, 810, 468, 742, 400, 1278, 1164, 1130, 788, 1552, 754},
            { 696, 308, 992,   0, 114, 650, 878, 502, 844, 890, 1232, 514, 628, 822, 1164, 560, 1358},
            { 582, 194, 878, 114,   0, 536, 764, 388, 730, 776, 1118, 400, 514, 708, 1050, 674, 1244},
            { 274, 502, 502, 650, 536,   0, 228, 308, 194, 240, 582, 776, 662, 628, 514, 1050, 708},
            { 502, 730, 274, 878, 764, 228,   0, 536, 194, 468, 354, 1004, 890, 856, 514, 1278, 480},
            { 194, 354, 810, 502, 388, 308, 536,   0, 342, 388, 730, 468, 354, 320, 662, 742, 856},
            { 308, 696, 468, 844, 730, 194, 194, 342,   0, 274, 388, 810, 696, 662, 320, 1084, 514},
            { 194, 742, 742, 890, 776, 240, 468, 388, 274,   0, 342, 536, 422, 388, 274, 810, 468},
            { 536, 1084, 400, 1232, 1118, 582, 354, 730, 388, 342,   0, 878, 764, 730, 388, 1152, 354},
            { 502, 594, 1278, 514, 400, 776, 1004, 468, 810, 536, 878,   0, 114, 308, 650, 274, 844},
            { 388, 480, 1164, 628, 514, 662, 890, 354, 696, 422, 764, 114,   0, 194, 536, 388, 730},
            { 354, 674, 1130, 822, 708, 628, 856, 320, 662, 388, 730, 308, 194,   0, 342, 422, 536},
            { 468, 1016, 788, 1164, 1050, 514, 514, 662, 320, 274, 388, 650, 536, 342,   0, 764, 194},
            { 776, 868, 1552, 560, 674, 1050, 1278, 742, 1084, 810, 1152, 274, 388, 422, 764,   0, 798},
            { 662, 1210, 754, 1358, 1244, 708, 480, 856, 514, 468, 354, 844, 730, 536, 194, 798,   0}
        };
        int[] demands = {0, 1, 1, 2, 4, 2, 4, 8, 8, 1, 2, 1, 2, 4, 4, 8, 8};
        int depot = 0;
        int numVehicles = 4;
        int vehicleCapacity = 15;

        return new CVRPInstance("OR-Tools CVRP example", depot, numVehicles, vehicleCapacity, demands, distances);
    }
}