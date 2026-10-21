package ga.mutation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.BinaryChromosome;
import ga.mutation.BitFlipMutation;
import ga.core.Chromosome;
import ga.core.FloatChromosome;
import ga.core.IntegerChromosome;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BitFlipMutationTests {

    private final BitFlipMutation op = new BitFlipMutation();
    private Random random;

    @BeforeEach
    void setUp() {
        random = new Random(42);
    }

    @Test
    @DisplayName("supports only binary chromosomes")
    void supportsOnlyBinary() {
        assertTrue(op.supports(new BinaryChromosome(new boolean[] {false, true, false, true})));
        assertFalse(op.supports(new IntegerChromosome(new int[] {1, 2, 3}, 1, 3)));
        assertFalse(op.supports(new FloatChromosome(new double[] {0.1, 0.2, 0.3}, 0.0, 1.0)));
    }

    @Test
    @DisplayName("rejects a non-binary chromosome with a clear error")
    void rejectsNonBinary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> op.mutate(new IntegerChromosome(new int[] {1, 2, 3}, 1, 3), 0.5, random));
        assertTrue(ex.getMessage().contains("BitFlipMutation"));
        assertTrue(ex.getMessage().contains("IntegerChromosome"));
    }

    @Test
    @DisplayName("Pm = 0 leaves the chromosome unchanged")
    void probabilityZeroChangesNothing() {
        BinaryChromosome chromosome = new BinaryChromosome(new boolean[] {false, true, false, true, true, false});
        op.mutate(chromosome, 0.0, random);
        assertArrayEquals(new boolean[] {false, true, false, true, true, false}, chromosome.getGenes());
    }

    @Test
    @DisplayName("Pm = 1 flips every gene")
    void probabilityOneFlipsEverything() {
        BinaryChromosome chromosome = new BinaryChromosome(new boolean[] {false, true, false, true, true, false});
        BinaryChromosome mutated = (BinaryChromosome) op.mutate(chromosome, 1.0, random);
        assertArrayEquals(new boolean[] {true, false, true, false, false, true}, mutated.getGenes());
    }

    @Test
    @DisplayName("Flip rate matches pm (statistical, fixed seed)")
    void flipRateMatchesPm() {
        int n = 100_000;
        BinaryChromosome chromosome = new BinaryChromosome(n);
        BinaryChromosome mutated = (BinaryChromosome) op.mutate(chromosome, 0.05, random);

        int flipped = 0;
        for (boolean g : mutated.getGenes()) {
            flipped += g ? 1 : 0;
        }

        // expected 5000, standard deviation about 69, so this window is about +/- 7 sigma
        assertTrue(flipped > 4_500 && flipped < 5_500, "flipped = " + flipped);
    }

    @Test
    @DisplayName("Genes stay 0 or 1 and the length is unchanged")
    void keepsBinaryValuesAndLength() {
        BinaryChromosome chromosome = new BinaryChromosome(1_000);
        op.mutate(chromosome, 0.3, random);

        assertEquals(1_000, chromosome.length());
        for (boolean g : chromosome.getGenes()) {
            assertTrue(g == false || g == true, "gene = " + g);
        }
    }
}