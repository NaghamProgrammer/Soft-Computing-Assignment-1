package ga.mutation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.BinaryChromosome;
import ga.core.FloatChromosome;
import ga.core.IntegerChromosome;
import ga.core.Chromosome;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SwapMutationTests {

    private final SwapMutation op = new SwapMutation();
    private Random random;

    @BeforeEach
    void setUp() {
        random = new Random(42);
    }

    @Test
    @DisplayName("Supports binary, integer and float chromosomes")
    void supportsAllThreeRepresentations() {
        assertTrue(op.supports(new BinaryChromosome(new boolean[] {false, true})));
        assertTrue(op.supports(new IntegerChromosome(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}, 0, 9)));
        assertTrue(op.supports(new FloatChromosome(new double[] {0.0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9}, 0.0, 1.0)));
    }

    @Test
    @DisplayName("Pm = 0 never mutates")
    void probabilityZeroChangesNothing() {
        IntegerChromosome chromosome = new IntegerChromosome(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}, 0, 9);
        int[] before = chromosome.getGenes().clone();
        for (int i = 0; i < 100; i++) {
            Chromosome mutated = op.mutate(chromosome, 0.0, random);
            chromosome = (IntegerChromosome) mutated;
        }
        assertArrayEquals(before, chromosome.getGenes());
    }

    @Test
    @DisplayName("Pm = 1 alters the chromosome when length >= 2")
    void probabilityOneMutatesChromosome() {
        IntegerChromosome chromosome = new IntegerChromosome(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}, 0, 9);
        int[] before = chromosome.getGenes().clone();
        
        Chromosome mutated = op.mutate(chromosome, 1.0, random);
        int[] after = ((IntegerChromosome) mutated).getGenes();
        
        // With pm = 1.0 per gene, elements will be swapped around
        assertFalse(Arrays.equals(before, after));
        assertEquals(before.length, after.length);
    }

    @Test
    @DisplayName("Chromosomes with one gene are left alone")
    void tooShortToSwap() {
        IntegerChromosome one = new IntegerChromosome(new int[] {7}, 1, 9);
        Chromosome mutatedOne = op.mutate(one, 1.0, random);
        assertArrayEquals(new int[] {7}, ((IntegerChromosome) mutatedOne).getGenes());
    }

    @Test
    @DisplayName("Works on binary chromosomes")
    void worksOnBinary() {
        BinaryChromosome chromosome = new BinaryChromosome(new boolean[] {false, true});
        Chromosome mutated = op.mutate(chromosome, 1.0, random);
        assertTrue(mutated instanceof BinaryChromosome);
        assertEquals(2, mutated.length());
    }

    @Test
    @DisplayName("Works on float chromosomes and keeps the same gene set values")
    void worksOnFloat() {
        FloatChromosome chromosome = new FloatChromosome(new double[] {0.1, 0.2, 0.3}, 0.0, 1.0);
        Chromosome mutated = op.mutate(chromosome, 1.0, random);

        double[] genes = ((FloatChromosome) mutated).getGenes();
        double[] sorted = genes.clone();
        Arrays.sort(sorted);
        assertArrayEquals(new double[] {0.1, 0.2, 0.3}, sorted, 0.0);
    }
}