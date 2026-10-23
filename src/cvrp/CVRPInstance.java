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
}