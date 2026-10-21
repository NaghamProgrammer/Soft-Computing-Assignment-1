package ga.replacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ga.core.BinaryChromosome;
import ga.replacement.GenerationalReplacement;
import ga.core.Chromosome;
import ga.core.Population;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GenerationalReplacementTests {

    private GenerationalReplacement replacement;
    private Population population;
    private Chromosome[] offspringExact;
    private Chromosome[] offspringMore;
    private Chromosome[] offspringLess;

    @BeforeEach
    void setUp() {
        replacement = new GenerationalReplacement();
        
        // Create a population of size 3
        population = new Population(Arrays.asList(
            new BinaryChromosome(new boolean[] {true}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {true})
        ));

        // Offspring sets
        offspringExact = new Chromosome[] {
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false})
        };

        offspringMore = new Chromosome[] {
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false})
        };

        offspringLess = new Chromosome[] {
            new BinaryChromosome(new boolean[] {false}),
            new BinaryChromosome(new boolean[] {false})
        };
    }

    @Test
    @DisplayName("Supports offspring length >= population size")
    void testSupports() {
        assertTrue(replacement.supports(population, offspringExact));
        assertTrue(replacement.supports(population, offspringMore));
        assertFalse(replacement.supports(population, offspringLess));  // It won't happen
    }

    @Test
    @DisplayName("Replaces population with exact number of offspring")
    void testReplaceExact() {
        Population nextGen = replacement.replace(population, offspringExact);
        assertEquals(population.size(), nextGen.size());
        for (int i = 0; i < offspringExact.length; i++) {
            assertEquals(offspringExact[i], nextGen.get(i));
        }
    }

    @Test
    @DisplayName("Truncates excess offspring when offspring pool is larger than population size")
    void testReplaceMore() {
        Population nextGen = replacement.replace(population, offspringMore);
        assertEquals(population.size(), nextGen.size());
        for (int i = 0; i < population.size(); i++) {
            assertEquals(offspringMore[i], nextGen.get(i));
        }
    }

    @Test
    @DisplayName("Throws exception when offspring array is smaller than population size")
    void testReplaceThrowsWhenUnsupported() {
        assertThrows(IllegalArgumentException.class, () -> {
            replacement.replace(population, offspringLess);
        });
    }
}