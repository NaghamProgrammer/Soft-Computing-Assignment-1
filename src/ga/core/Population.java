package ga.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;


public class Population implements Iterable<Chromosome> {

    private final List<Chromosome> members;

    public Population() {
        this.members = new ArrayList<>();
    }

    public Population(Collection<? extends Chromosome> chromosomes) {
        this.members = new ArrayList<>(chromosomes);
    }

    //Generating a random population
    public static Population generate(ChromosomeFactory factory, int size, Random rng) {
        Population p = new Population();
        for (int i = 0; i < size; i++) p.add(factory.create(rng));
        return p;
    }

    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public Chromosome get(int index) {
        return members.get(index);
    }

    public void set(int index, Chromosome c) {
        members.set(index, c);
    }

    public void add(Chromosome c) {
        members.add(c);
    }

    public List<Chromosome> getMembers() {
        return Collections.unmodifiableList(members);
    }

    @Override
    public Iterator<Chromosome> iterator() {
        return getMembers().iterator();
    }

    //Shallow copy of the list (chromosome objects are shared)
    public Population shallowCopy() {
        return new Population(members);
    }

    //Index of the member with the highest quality
    public int indexOfBest() {
        int best = 0;
        for (int i = 1; i < members.size(); i++) {
            if (members.get(i).getQuality() > members.get(best).getQuality()) best = i;
        }
        return best;
    }


    public int indexOfWorst() {
        int worst = 0;
        for (int i = 1; i < members.size(); i++) {
            if (members.get(i).getQuality() < members.get(worst).getQuality()) worst = i;
        }
        return worst;
    }

    public Chromosome getBest() {
        return members.get(indexOfBest());
    }

    public Chromosome getWorst() {
        return members.get(indexOfWorst());
    }

    //Members sorted from best to worst quality (new list, population unchanged)
    public List<Chromosome> sortedByQualityDescending() {
        List<Chromosome> sorted = new ArrayList<>(members);
        sorted.sort(Comparator.comparingDouble(Chromosome::getQuality).reversed());
        return sorted;
    }

    public double averageQuality() {
        double sum = 0;
        for (Chromosome c : members) sum += c.getQuality();
        return sum / members.size();
    }


    public double[] selectionWeights() {
        int n = members.size();
        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
        for (Chromosome c : members) {
            double q = c.getQuality();
            if (q < min) min = q;
            if (q > max) max = q;
        }
        double range = max - min;
        double[] w = new double[n];
        //This condition handles cases where calculating the normal weights would be problematic.
        //!(range > 0) is true when the range is zero, negative, or NaN.
        //Double.isInfinite(range) checks whether the range is infinite.
        if (!(range > 0) || Double.isInfinite(range)) {
            java.util.Arrays.fill(w, 1.0);
            return w;
        }
        for (int i = 0; i < n; i++) {
            //The equation comes from normalizing the quality scores to a range between 0 and 1, then adding 0.05 so that even the worst chromosome has a positive selection weight
            w[i] = (members.get(i).getQuality() - min) / range + 0.05;
        }
        return w;
    }
}