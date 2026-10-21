package ga.replacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.BinaryChromosome;
import ga.core.Chromosome;
import ga.core.Population;
import ga.replacement.SteadyStateReplacement;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SteadyStateReplacementTests {

    private Population population;
    private Chromosome[] offspring;

    @BeforeEach
    void setUp() {
        // Create a population of size 5
        population = new Population(Arrays.asList(
            new BinaryChromosome(new boolean[] {true}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {true}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {true})
        ));

        // Create some offspring
        offspring = new Chromosome[] {
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false})
        };
    }

    @Test
    @DisplayName("Supports always returns true for SteadyStateReplacement")
    void testSupports() {
        SteadyStateReplacement strategy = new SteadyStateReplacement(2);
        assertTrue(strategy.supports(population, offspring));
    }

    @Test
    @DisplayName("Throws exception when k exceeds population size")
    void testKExceedsPopulationSize() {
        SteadyStateReplacement strategy = new SteadyStateReplacement(10);
        assertThrows(IllegalArgumentException.class, () -> {
            strategy.replace(population, offspring);
        });
    }

    @Test
    @DisplayName("Throws exception when population or offspring is null")
    void testNullArguments() {
        SteadyStateReplacement strategy = new SteadyStateReplacement(2);
        assertThrows(IllegalArgumentException.class, () -> {
            strategy.replace(null, offspring);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            strategy.replace(population, null);
        });
    }

    @Test
    @DisplayName("Replaces members and preserves population size")
    void testReplacePreservesSize() {
        SteadyStateReplacement strategy = new SteadyStateReplacement(2);
        Population nextGen = strategy.replace(population, offspring);

        assertNotNull(nextGen);
        assertEquals(population.size(), nextGen.size());
    }
}