package cvrp;
import ga.core.Chromosome;
import ga.core.IntegerChromosome;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts a CVRP chromosome into vehicle routes
 * 
 * Representation: an IntegerChromosome that is a permutation of 1-C, where C is
 * the number of customers, Gene value g stands for the g-th customer of the
 * instance 
 *
 * Decoding (sequential fill):
 *   - vehicles are filled one after another following the order of the permutation
 *   - a customer goes to the current vehicle if it still fits in its capacity
 *     otherwise the next vehicle is started
 *   - after the last vehicle, the remaining customers are all put on the last
 *     vehicle even if it overflows. That produces a capacity violation which the feasibility checker detects and the penalty method punishes
 */
public class CVRPDecoder {

    private final CVRPInstance instance;
    private final int[] customerIndices;   

    public CVRPDecoder(CVRPInstance instance) {
        if (instance == null) throw new IllegalArgumentException("instance must not be null");
        this.instance = instance;
        this.customerIndices = instance.getCustomerIndices();
    }

    public CVRPInstance getInstance() {
        return instance;
    }

    // Length the chromosome must have one gene per customer
    public int getChromosomeLength() {
        return instance.getNumCustomers();
    }

    //Smallest gene value first value of the permutation
    public int getFirstGeneValue() {
        return 1;
    }

    //decoding
    public List<List<Integer>> decode(Chromosome chromosome) {
        IntegerChromosome c = requireValid(chromosome);
        int capacity = instance.getVehicleCapacity();
        int numVehicles = instance.getNumVehicles();

        List<List<Integer>> routes = new ArrayList<>(numVehicles);
        for (int v = 0; v < numVehicles; v++) routes.add(new ArrayList<>());

        int vehicle = 0;
        int load = 0;
        for (int i = 0; i < c.length(); i++) {
            int customer = customerIndices[c.getGene(i) - 1];
            int demand = instance.getDemand(customer);

            boolean fits = load + demand <= capacity;
            boolean isLastVehicle = vehicle == numVehicles - 1;
            if (!fits && !isLastVehicle && load > 0) {
                vehicle++;
                load = 0;
            }
            routes.get(vehicle).add(customer);
            load += demand;
        }
        return routes;
    }


    // helpers for fitness / feasibility
    //Total demand carried by a route
    public int routeDemand(List<Integer> route) {
        int sum = 0;
        for (int customer : route) sum += instance.getDemand(customer);
        return sum;
    }

    // Distance of depot -> customers in order -> depot and an empty route costs 0.
    public int routeDistance(List<Integer> route) {
        if (route.isEmpty()) return 0;
        int depot = instance.getDepotIndex();
        int dist = instance.getDistance(depot, route.get(0));
        for (int i = 1; i < route.size(); i++) {
            dist += instance.getDistance(route.get(i - 1), route.get(i));
        }
        dist += instance.getDistance(route.get(route.size() - 1), depot);
        return dist;
    }

    // Sum of the distances of all routes.
    public int totalDistance(List<List<Integer>> routes) {
        int sum = 0;
        for (List<Integer> route : routes) sum += routeDistance(route);
        return sum;
    }

    // validation
    private IntegerChromosome requireValid(Chromosome chromosome) {
        if (!(chromosome instanceof IntegerChromosome)) {
            throw new IllegalArgumentException("CVRPDecoder needs an IntegerChromosome but got "
                    + (chromosome == null ? "null" : chromosome.getClass().getSimpleName()));
        }
        IntegerChromosome c = (IntegerChromosome) chromosome;
        int n = instance.getNumCustomers();
        if (c.length() != n) {
            throw new IllegalArgumentException("Chromosome length must be " + n + " but was " + c.length());
        }
        if (c.getLowerBound() != 1 || c.getUpperBound() != n || !c.isPermutation()) {
            throw new IllegalArgumentException("Chromosome must be a permutation of 1.." + n + ": " + c.genesToString());
        }
        return c;
    }
}