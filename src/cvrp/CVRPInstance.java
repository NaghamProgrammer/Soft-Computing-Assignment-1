package cvrp;
import java.util.Arrays;

public final class CVRPInstance {

    private final String name;
    private final int numLocations;
    private final int depotIndex;
    private final int numVehicles;
    private final int vehicleCapacity;
    private final int[] demands;  
    private final int[][] distances; //distances[i][j] = cost of travelling i -> j

    public CVRPInstance(String name, int depotIndex, int numVehicles,
                        int vehicleCapacity, int[] demands, int[][] distances) {
        validate(depotIndex, numVehicles, vehicleCapacity, demands, distances);

        this.name = name;
        this.numLocations = demands.length;
        this.depotIndex = depotIndex;
        this.numVehicles = numVehicles;
        this.vehicleCapacity = vehicleCapacity;
        this.demands = demands.clone();
        this.distances = new int[numLocations][];
        for (int i = 0; i < numLocations; i++) {
            this.distances[i] = distances[i].clone();  //defensive deep copy of the distance matrix
        }
    }

    //validation
    private static void validate(int depotIndex, int numVehicles, int vehicleCapacity,
                                 int[] demands, int[][] distances) {
        if (demands == null || distances == null) {
            throw new IllegalArgumentException("Demands and distances must not be null.");
        }
        int n = demands.length;
        if (n < 2) {
            throw new IllegalArgumentException("Instance needs a depot and at least one customer.");
        }
        if (depotIndex < 0 || depotIndex >= n) {
            throw new IllegalArgumentException("Depot index out of range: " + depotIndex);
        }
        if (numVehicles <= 0) {
            throw new IllegalArgumentException("Number of vehicles must be positive.");
        }
        if (vehicleCapacity <= 0) {
            throw new IllegalArgumentException("Vehicle capacity must be positive.");
        }
        if (distances.length != n) {
            throw new IllegalArgumentException("Distance matrix must be " + n + "x" + n + ".");
        }
        if (demands[depotIndex] != 0) {
            throw new IllegalArgumentException("Depot demand must be 0.");
        }

        long totalDemand = 0;
        for (int i = 0; i < n; i++) {
            if (distances[i] == null || distances[i].length != n) {
                throw new IllegalArgumentException("Distance matrix must be square (" + n + "x" + n + ").");
            }
            if (distances[i][i] != 0) {
                throw new IllegalArgumentException("Distance from a location to itself must be 0 (row " + i + ").");
            }
            for (int j = 0; j < n; j++) {
                if (distances[i][j] < 0) {
                    throw new IllegalArgumentException("Negative distance at [" + i + "][" + j + "].");
                }
            }
            if (i != depotIndex) {
                if (demands[i] <= 0) {
                    throw new IllegalArgumentException("Customer " + i + " must have positive demand.");
                }
                if (demands[i] > vehicleCapacity) {
                    throw new IllegalArgumentException("Customer " + i + " demand (" + demands[i]
                            + ") exceeds vehicle capacity (" + vehicleCapacity + "); no feasible solution.");
                }
                totalDemand += demands[i];
            }
        }
        if (totalDemand > (long) numVehicles * vehicleCapacity) {
            throw new IllegalArgumentException("Total demand (" + totalDemand + ") exceeds fleet capacity ("
                    + (long) numVehicles * vehicleCapacity + "); no feasible solution.");
        }
    }

    //getters
    public String getName(){ return name; }
    public int getNumLocations(){ return numLocations; }
    public int getNumCustomers(){ return numLocations - 1; }
    public int getDepotIndex(){ return depotIndex; }
    public int getNumVehicles(){ return numVehicles; }
    public int getVehicleCapacity(){ return vehicleCapacity; }

    public int getDemand(int location) {
        return demands[location];
    }

    public int getDistance(int from, int to) {
        return distances[from][to];
    }

    // Sum of all customer demands
    public int getTotalDemand() {
        int sum = 0;
        for (int d : demands) sum += d;
        return sum;
    }

    //Customer location indices every index except the depot in ascending order
    public int[] getCustomerIndices() {
        int[] customers = new int[getNumCustomers()];
        int k = 0;
        for (int i = 0; i < numLocations; i++) {
            if (i != depotIndex) customers[k++] = i;
        }
        return customers;
    }

    public boolean isCustomer(int location) {
        return location >= 0 && location < numLocations && location != depotIndex;
    }

    public int[] getDemands() {
        return demands.clone();
    }

    @Override
    public String toString() {
        return "CVRPInstance{name='" + name + "', locations=" + numLocations
                + ", vehicles=" + numVehicles + ", capacity=" + vehicleCapacity
                + ", totalDemand=" + getTotalDemand() + ", demands=" + Arrays.toString(demands) + "}";
    }

    

    //OR-Tools example instance 
    public static CVRPInstance createORToolsExample() {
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
        return new CVRPInstance("OR-Tools CVRP example", 0, 4, 15, demands, distances);
    }
}