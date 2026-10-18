# Genetic Algorithm Toolbox

A modular, object-oriented Genetic Algorithm (GA) toolbox implemented in Java for solving optimization problems. The toolbox is demonstrated by solving the **Capacitated Vehicle Routing Problem (CVRP)**.

The toolbox is designed to be reusable: the GA itself does not depend on CVRP-specific logic. Instead, each optimization problem supplies its own fitness evaluation and feasibility-checking functions.

## 1. Project Overview

The project has two main parts:

- **GA Toolbox:** Provides chromosome representations, selection, crossover, mutation, replacement, feasibility checking, and infeasibility handling.
- **CVRP Application:** Defines the CVRP problem, evaluates route costs, checks vehicle-capacity constraints, and displays the resulting solution.

The application displays the CVRP solution directly. GA configuration is performed in code rather than through interactive menus.

## 2. Genetic Algorithm Workflow

The algorithm starts by generating a random initial population. It then repeatedly selects parents, applies genetic operators, checks feasibility, and updates the population until the maximum number of iterations is reached.

```mermaid
flowchart TD
    A["Configure GA and problem-specific functions"] --> B["Validate operator compatibility"]
    B --> C["Generate random initial population"]
    C --> D["Evaluate fitness and check feasibility"]
    D --> E{"Maximum iterations reached?"}
    E -- Yes --> F["Return the best solution"]
    E -- No --> G["Select parents"]
    G --> H{"Apply crossover?"}
    H -- Yes --> I["Perform crossover"]
    H -- No --> J["Keep selected offspring"]
    I --> K["Check feasibility after crossover"]
    K --> L["Penalize infeasible offspring"]
    L --> M{"Apply mutation?"}
    J --> M
    M -- Yes --> N["Perform mutation"]
    M -- No --> O["Continue with current offspring"]
    N --> P["Check feasibility after mutation"]
    P --> Q["Penalize if still infeasible"]
    O --> R["Evaluate/update fitness as needed"]
    Q --> R
    R --> S["Apply replacement strategy"]
    S --> E
```

### Why is feasibility checked twice?

Feasibility is checked at **two separate stages** because crossover and mutation can each change a chromosome and cause it to violate the problem's constraints.

1. **After crossover:** Check each resulting offspring. If an offspring is infeasible, apply the selected penalty mechanism.
2. **After mutation, if mutation occurs:** Check the modified offspring again. Mutation may create a constraint violation, or it may repair an existing one.

The second check is important because a chromosome that was infeasible after crossover may become feasible after mutation. In that case, its fitness should be evaluated without the infeasibility penalty.

If mutation does not occur, there is no new mutation stage to check. The offspring retains the feasibility status established after crossover, assuming no other operation has changed it.

The fitness used by selection and replacement must reflect the chromosome's **current state** and whether it is feasible.

## 3. Handling Infeasible Solutions: Penalty Method

The toolbox uses a **penalty method**, rather than discarding infeasible solutions (also called a death-penalty approach).

### Why not discard infeasible solutions?

Discarding an infeasible offspring immediately removes it from the population. If many offspring are infeasible, repeatedly discarding them can reduce the population size unless the algorithm generates additional individuals to replace them.

A shrinking population can reduce genetic diversity and make the search less effective.

### Why use a penalty instead?

Instead of immediately removing an infeasible solution, the toolbox applies a penalty that makes it less desirable during selection.

This has two important effects:

- **Reduced selection chance:** The penalty worsens the solution's fitness or selection score, making it less likely to be selected than a comparable feasible solution.
- **Opportunity for improvement:** The solution is not automatically assigned a zero chance of selection or removed from the population. It may be selected again and become feasible through a later crossover or mutation.

For example, a CVRP chromosome may initially produce a route whose total demand exceeds a vehicle's capacity. The penalty discourages the algorithm from favoring that solution. However, a subsequent genetic operation could rearrange customers among routes and produce a capacity-feasible solution.

This approach preserves potentially useful genetic material while encouraging the population to move toward feasible solutions.

**Important:** The penalty must be incorporated consistently into fitness evaluation and selection. Since CVRP is a minimization problem, the implementation must ensure that penalized solutions are treated as worse than comparable feasible solutions. The exact penalty calculation should be defined in the infeasibility handler.

## 4. GA Configuration

The algorithm uses configurable hyperparameters with defaults. If a problem does not override a parameter, the toolbox uses the corresponding default value.

| Hyperparameter | Default |
|---|---:|
| Population size (`popSize`) | 50 |
| Crossover probability (`Pc`) | 0.9 |
| Mutation probability (`Pm`) | 0.05 |
| Maximum iterations (`maxIterations`) | To be defined |

The values for population size, crossover probability, and mutation probability follow the values chosen from the lecture material (Lec 2 Slide 10).

Configuration is performed in code. The configuration is validated before the algorithm begins, including checking that the selected operators support the chosen chromosome representation.

## 5. Chromosome Representations

The toolbox supports three representations:

- **Binary chromosome:** Represents a solution using binary values.
- **Integer chromosome:** Represents a solution using integer values.
- **Floating-point chromosome:** Represents a solution using real-valued genes.

The representation is independent of the optimization problem. The appropriate chromosome factory generates individuals for the problem being solved.

Not every genetic operator is valid for every representation. For example, bit-flip mutation is intended for binary chromosomes, while order crossover requires a valid permutation-based encoding.

## 6. Genetic Operators

### Selection

Two selection strategies are provided:

- **Roulette-wheel selection:** Selects individuals according to their relative selection scores.
- **Tournament selection:** Selects the best individual from a randomly chosen subset of the population.

### Crossover

Two crossover strategies are provided:

- **Multi-point crossover:** Exchanges genetic material between parents at multiple crossover points.
- **Order crossover:** Constructs offspring while preserving the relative ordering of elements from permutation-based parents.

Order crossover is appropriate only when the chromosome encoding and parent values satisfy its permutation requirements.

### Mutation

Three mutation strategies are provided:

- **Bit-flip mutation:** For each binary gene, generate a random number \(r \in [0,1]\). If \(r \leq P_m\), flip the bit; otherwise, leave it unchanged.
- **Swap mutation:** Swaps the positions of selected genes.
- **Uniform mutation:** Replaces selected genes with values sampled uniformly from the permitted range.

Each mutation strategy must validate that it supports the chromosome representation and the encoding constraints it requires.

### Replacement

Two replacement strategies are provided:

- **Generational replacement:** Replaces the existing population with the newly generated population.
- **Steady-state replacement:** Replaces selected individuals in the existing population with new offspring.

## 7. Operator Compatibility and Validation

The toolbox prevents incompatible configurations before the GA starts.

For example, selecting `BitFlipMutation` for an `IntegerChromosome` should produce a clear configuration error rather than silently applying an invalid operation.

The design uses:

- A `supports(...)` method in the crossover and mutation strategy interfaces to declare which chromosome representations each operator supports.
- An `OperatorCompatibilityValidator` to validate the configured operators before generating the initial population.
- Runtime checks inside operators to guard against invalid inputs.
- Additional encoding checks when required. For example, order crossover must validate that its parents contain valid permutations.

This separates **representation compatibility** from **encoding validity**. An operator supporting the integer chromosome class does not automatically mean that every possible integer sequence is a valid permutation.

## 8. CVRP Application

The CVRP application uses the toolbox to find routes that minimize total travel cost while respecting vehicle-capacity constraints.

The problem-specific components provide:

- The CVRP instance, including customer information, demands, distances, and vehicle capacity.
- A chromosome factory that generates candidate solutions.
- A decoder that converts a chromosome into vehicle routes.
- A fitness function that evaluates total routing cost and accounts for infeasibility.
- A feasibility checker that verifies the problem's constraints.
- A solution printer that displays the final routes and total cost.

The toolbox remains independent of these CVRP-specific components, allowing it to be reused for other optimization problems by providing different factories, fitness functions, and feasibility checkers.


## 9. Project Structure

```text
src/
├── ga/
│   ├── core/
│   │   ├── Chromosome.java
│   │   ├── BinaryChromosome.java
│   │   ├── IntegerChromosome.java
│   │   ├── FloatChromosome.java
│   │   ├── ChromosomeFactory.java
│   │   ├── Population.java
│   │   ├── GAConfig.java
│   │   ├── GeneticAlgorithm.java
│   │   ├── GAResult.java
│   │   └── OperatorCompatibilityValidator.java
│   ├── problem/
│   │   ├── FitnessFunction.java
│   │   └── FeasibilityChecker.java
│   ├── selection/
│   │   ├── SelectionStrategy.java
│   │   ├── TournamentSelection.java
│   │   └── RouletteWheelSelection.java
│   ├── crossover/
│   │   ├── CrossoverStrategy.java
│   │   ├── MultiPointCrossover.java
│   │   └── OrderCrossover.java
│   ├── mutation/
│   │   ├── MutationStrategy.java
│   │   ├── BitFlipMutation.java
│   │   ├── SwapMutation.java
│   │   └── UniformMutation.java
│   ├── replacement/
│   │   ├── ReplacementStrategy.java
│   │   ├── GenerationalReplacement.java
│   │   └── SteadyStateReplacement.java
│   └── infeasible/
│       ├── InfeasibilityHandler.java
│       └── PenaltyHandler.java
│
└── cvrp/
    ├── CVRPInstance.java
    ├── CVRPDecoder.java
    ├── CVRPFitness.java
    ├── CVRPFeasibility.java
    ├── CVRPChromosomeFactory.java
    ├── CVRPSolutionPrinter.java
    └── Main.java
```

## 10. Design Principles

The toolbox follows these principles:

- **Modularity:** Each GA component has a distinct responsibility.
- **Reusability:** Problem-specific fitness and feasibility logic is supplied through interfaces.
- **Configurable behavior:** Users can select operators and configure hyperparameters.
- **Early validation:** Invalid operator combinations are rejected before the algorithm begins.
- **Constraint awareness:** Feasibility is checked after crossover and again after mutation when mutation occurs.
- **Population preservation:** Infeasible solutions are penalized rather than immediately discarded.
- **Separation of concerns:** The CVRP application uses the toolbox but does not contain the general GA implementation.
