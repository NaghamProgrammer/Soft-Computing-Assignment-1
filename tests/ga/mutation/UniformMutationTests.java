package ga.mutation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.BinaryChromosome;
import ga.core.Chromosome;
import ga.core.FloatChromosome;
import ga.core.IntegerChromosome;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UniformMutationTests {

    private final UniformMutation op = new UniformMutation();
    private Random random;

    @BeforeEach
    void setUp() {
        random = new Random(42);
    }

    @Test
    @DisplayName("Supports float and integer chromosomes, but not binary")
    void supportsFloatAndInteger() {
        assertTrue(op.supports(new FloatChromosome(new double[] {0.1, 0.2, 0.3}, 0.0, 1.0)));
        assertTrue(op.supports(new IntegerChromosome(new int[] {1, 2, 3}, 0, 10)));
        assertFalse(op.supports(new BinaryChromosome(new boolean[] {false, true})));
    }

    @Test
    @DisplayName("Reject unsupported chromosome with clear error")
    void rejectsUnsupported() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> op.mutate(new BinaryChromosome(new boolean[] {true, false}), 0.5, random));
        assertTrue(ex.getMessage().contains("UniformMutation") || ex.getMessage().contains("BinaryChromosome") || ex.getMessage().contains("supported"));
    }

    @Test
    @DisplayName("Pm = 0 leaves float and integer chromosomes unchanged")
    void probabilityZeroChangesNothing() {
        double[] floatInitial = {0.2, 0.5, 0.8};
        FloatChromosome floatChrom = new FloatChromosome(floatInitial, 0.0, 1.0);
        Chromosome mutatedFloat = op.mutate(floatChrom, 0.0, random);
        assertArrayEquals(floatInitial, ((FloatChromosome) mutatedFloat).getGenes(), 1e-9);

        int[] intInitial = {5, 5, 5};
        IntegerChromosome intChrom = new IntegerChromosome(intInitial, 0, 10);
        Chromosome mutatedInt = op.mutate(intChrom, 0.0, random);
        assertArrayEquals(intInitial, ((IntegerChromosome) mutatedInt).getGenes());
    }

    @Test
    @DisplayName("Pm = 1 mutates float genes within bounds [LB, UB]")
    void probabilityOneMutatesFloatWithinBounds() {
        double lb = 0.0;
        double ub = 1.0;
        double[] initial = {0.5, 0.5, 0.5};
        FloatChromosome chromosome = new FloatChromosome(initial, lb, ub);

        Chromosome mutated = op.mutate(chromosome, 1.0, random);
        double[] after = ((FloatChromosome) mutated).getGenes();

        assertEquals(initial.length, after.length);
        for (double g : after) {
            assertTrue(g >= lb && g <= ub, "Gene " + g + " out of bounds [" + lb + ", " + ub + "]");
        }
    }

    @Test
    @DisplayName("Pm = 1 mutates integer genes within bounds [LB, UB]")
    void probabilityOneMutatesIntegerWithinBounds() {
        int lb = 0;
        int ub = 10;
        int[] initial = {5, 5, 5, 5, 5};
        IntegerChromosome chromosome = new IntegerChromosome(initial, lb, ub);

        Chromosome mutated = op.mutate(chromosome, 1.0, random);
        int[] after = ((IntegerChromosome) mutated).getGenes();

        assertEquals(initial.length, after.length);
        for (int g : after) {
            assertTrue(g >= lb && g <= ub, "Gene " + g + " out of bounds [" + lb + ", " + ub + "]");
        }
    }

    @Test
    @DisplayName("Length remains unchanged after mutation")
    void keepsLengthUnchanged() {
        FloatChromosome chromosome = new FloatChromosome(new double[] {0.1, 0.2, 0.3, 0.4}, 0.0, 1.0);
        Chromosome mutated = op.mutate(chromosome, 0.5, random);
        assertEquals(4, mutated.length());
    }
}