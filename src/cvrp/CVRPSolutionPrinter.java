package cvrp;
import ga.core.Chromosome;
import ga.core.GAResult;
import java.io.PrintStream;
import java.util.List;


//Prints a CVRP solution in the same format as the OR-Tools CVRP example
public class CVRPSolutionPrinter {
    private final CVRPInstance instance;
    private final CVRPDecoder decoder;

    public CVRPSolutionPrinter(CVRPDecoder decoder) {
        if (decoder == null) throw new IllegalArgumentException("decoder must not be null");
        this.decoder = decoder;
        this.instance = decoder.getInstance();
    }

    public void print(GAResult result) {
        print(result, System.out);
    }

    public void print(GAResult result, PrintStream out) {
        out.print(format(result.getBestSolution()));
        if (!result.isBestFeasible()) {
            out.println();
            out.println("no feasible solution was found the routes above exceed vehicle capacity.");
        }
    }

    public void print(Chromosome chromosome) {
        System.out.print(format(chromosome));
    }

    //the OR-Tools style text for one chromosome
    public String format(Chromosome chromosome) {
        List<List<Integer>> routes = decoder.decode(chromosome);
        int depot = instance.getDepotIndex();

        StringBuilder sb = new StringBuilder();
        sb.append("Objective: ").append(decoder.totalDistance(routes)).append('\n');

        int totalDistance = 0;
        int totalLoad = 0;

        for (int v = 0; v < routes.size(); v++) {
            List<Integer> route = routes.get(v);
            int load = 0;

            sb.append("Route for vehicle ").append(v).append(":\n");
            sb.append(' ').append(depot).append(" Load(0) -> ");
            for (int customer : route) {
                load += instance.getDemand(customer);
                sb.append(' ').append(customer).append(" Load(").append(load).append(") -> ");
            }
            sb.append(' ').append(depot).append(" Load(").append(load).append(")\n");

            int distance = decoder.routeDistance(route);
            sb.append("Distance of the route: ").append(distance).append("m\n");
            sb.append("Load of the route: ").append(load).append("\n\n");

            totalDistance += distance;
            totalLoad += load;
        }

        sb.append("Total distance of all routes: ").append(totalDistance).append("m\n");
        sb.append("Total load of all routes: ").append(totalLoad).append('\n');
        return sb.toString();
    }
}