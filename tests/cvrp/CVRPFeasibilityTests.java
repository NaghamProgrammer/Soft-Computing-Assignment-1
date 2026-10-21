package cvrp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.IntegerChromosome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CVRPFeasibilityTests {

    private CVRPInstance instance;
    private CVRPDecoder decoder;
    private CVRPFeasibility feasibility;

    @BeforeEach
    void setUp() {
        instance = CVRPInstance.createORToolsExample();
        decoder = new CVRPDecoder(instance);
        feasibility = new CVRPFeasibility(decoder);
    }

    @Test
    @DisplayName("An identity permutation chromosome is evaluated correctly by feasibility")
    void testFeasibilityWithIdentityPermutation() {
        int[] genes = new int[instance.getNumCustomers()];
        for (int i = 0; i < genes.length; i++) {
            genes[i] = i + 1;
        }
        IntegerChromosome chromosome = new IntegerChromosome(genes, 1, instance.getNumCustomers());

        boolean isFeasible = feasibility.isFeasible(chromosome);
        double violation = feasibility.violationDegree(chromosome);

        if (isFeasible) {
            assertEquals(0.0, violation, 1e-9);
        } else {
            assertTrue(violation > 0.0);
        }
    }

    @Test
    @DisplayName("Feasibility is true and violation is 0 when all routes fit within capacity")
    void testFeasibleRouteAssignment() {
        int[][] distances = {
            {0, 10, 10},
            {10, 0, 5},
            {10, 5, 0}
        };
        int[] demands = {0, 5, 5};
        CVRPInstance smallInstance = new CVRPInstance("Small", 0, 2, 10, demands, distances);
        CVRPDecoder smallDecoder = new CVRPDecoder(smallInstance);
        CVRPFeasibility smallFeasibility = new CVRPFeasibility(smallDecoder);

        IntegerChromosome chromosome = new IntegerChromosome(new int[] {1, 2}, 1, 2);

        assertTrue(smallFeasibility.isFeasible(chromosome));
        assertEquals(0.0, smallFeasibility.violationDegree(chromosome));
    }

    @Test
    @DisplayName("Feasibility is false and violation degree equals excess load when the last vehicle overflows")
    void testInfeasibleRouteAssignment() {
        // 2 vehicles of capacity 10. Total capacity = 20. Total demand = 18 (valid instance).
        int[][] distances = {
            {0, 10, 10, 10},
            {10, 0, 5, 5},
            {10, 5, 0, 5},
            {10, 5, 5, 0}
        };
        int[] demands = {0, 6, 6, 6};
        CVRPInstance smallInstance = new CVRPInstance("SmallOverflow", 0, 2, 10, demands, distances);
        CVRPDecoder smallDecoder = new CVRPDecoder(smallInstance);
        CVRPFeasibility smallFeasibility = new CVRPFeasibility(smallDecoder);

        // load 12 (capacity 10, excess = 2), v1: 6, v2: 6 & 6
        IntegerChromosome chromosome = new IntegerChromosome(new int[] {1, 2, 3}, 1, 3);

        assertFalse(smallFeasibility.isFeasible(chromosome));
        assertEquals(2.0, smallFeasibility.violationDegree(chromosome));
    }
}