package ga.selection;

import ga.core.Chromosome;
import java.util.List;

public interface SelectionStrategy{

 Chromosome select(List<Chromosome> population);

}