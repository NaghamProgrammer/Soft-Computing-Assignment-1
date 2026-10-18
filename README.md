# Genetic Algorithm Toolbox and CVRP Solver

## 1. Project Overview

This project implements a modular, object-oriented Genetic Algorithm (GA) toolbox in Java and demonstrates its use by solving the Capacitated Vehicle Routing Problem (CVRP).

The project consists of two main parts:

- **GA Toolbox:** A reusable library that provides different chromosome representations, selection methods, crossover methods, mutation methods, replacement methods, and infeasibility handling.
- **CVRP Solver:** An application that uses the GA toolbox to find a feasible CVRP solution with a low total routing cost.

The GA toolbox is designed to be independent of any particular optimization problem. Problem-specific behavior, including fitness evaluation, feasibility checking, and chromosome creation, is supplied through interfaces and implementations.

The toolbox also validates its configuration to prevent incompatible combinations, such as applying bit-flip mutation to a non-binary chromosome representation.

## 2. Program Execution and Configuration

The program does not require interactive menus. The CVRP application configures and runs the GA toolbox through code, then displays the resulting CVRP solution.

### 2.1. Hyperparameter Configuration

The toolbox provides default hyperparameter values through `GAConfig`. Users can override these defaults by specifying custom values in their code.

The default values for `popSize`, `Pc`, and `Pm` are based on the typical values mentioned in Lecture 2, Slide 10.

| Hyperparameter | Default value | Description |
|---|---:|---|
| `popSize` | 50 | Number of individuals in the population |
| `Pc` | 0.9 | Crossover probability |
| `Pm` | 0.05 | Mutation probability |
| `maxIterations` | To be defined | Maximum number of iterations before termination |

The default for `maxIterations` must be established during implementation.

The toolbox validates supplied hyperparameters before execution. Invalid values, such as probabilities outside the range [0, 1] or a non-positive population size, should be rejected with a clear error message.

### 2.2. Running the CVRP Solver

The CVRP application configures the GA toolbox using its problem-specific components:

- `CVRPChromosomeFactory` creates chromosomes appropriate for the CVRP representation.
- `CVRPFitness` evaluates the routing cost.
- `CVRPFeasibility` checks whether solutions satisfy the CVRP constraints.

The application also configures the desired selection, crossover, mutation, and replacement strategies.

The toolbox handles the evolutionary process independently of the CVRP implementation. Other optimization problems can reuse the toolbox by providing their own chromosome factory, fitness function, feasibility checker, and compatible strategies.

### 2.3. Displaying the Result

After the algorithm terminates, `Main` uses the CVRP solution representation and `CVRPSolutionPrinter` to display the resulting solution.

The output should include the routes, the total routing cost, and the feasibility status as appropriate.

The objective is to find a feasible solution with a low total routing cost.

## 3. Under-the-Hood Genetic Algorithm Flow

### 3.1. Configuration and Initialization

1. Read the hyperparameters from `GAConfig`, using defaults for any values not explicitly specified.
2. Receive the chromosome factory, fitness function, feasibility checker, and selected strategies.
3. Validate the configuration, including hyperparameter values and operator compatibility with the chromosome representation.
4. Generate an initial population of `popSize` random individuals using the chromosome factory.
5. Evaluate the initial population and account for infeasible individuals using the configured infeasibility handler.

### 3.2. Selection

The toolbox supports two selection methods:

- **Roulette Wheel Selection**
- **Tournament Selection**

Both implement `SelectionStrategy`. The genetic algorithm delegates individual selection to the configured strategy.

The implementation must account for the minimization objective when converting fitness values into selection probabilities.

### 3.3. Crossover

The toolbox supports two crossover methods:

- **Multi-point Crossover**
- **Order Crossover**

Both implement `CrossoverStrategy`.

The crossover probability `Pc` determines whether crossover is performed. The selected strategy defines how parent chromosomes produce offspring.

The toolbox must validate that the selected crossover operator is compatible with the chromosome representation and encoding. For example, order crossover requires an appropriate ordered or permutation-based representation.

### 3.4. Feasibility and Penalty Handling

Infeasible individuals are handled through a penalty-based approach rather than being automatically discarded.

This approach was selected because:

- Discarding infeasible individuals can reduce the population size.
- Penalties allow infeasible individuals to remain in the evolutionary process while reducing their preference for selection when appropriate.
- Infeasible individuals may become feasible after subsequent genetic operations.

`InfeasibilityHandler` defines the abstraction for handling infeasible individuals, and `PenaltyHandler` implements the penalty-based approach.

The penalty calculation must be consistent with the objective of minimizing routing cost and with the fitness values used by selection and replacement.

### 3.5. Mutation

The toolbox supports three mutation methods:

- **Bit-flip Mutation**
- **Swap Mutation**
- **Uniform Mutation**

All implement `MutationStrategy`.

The selected mutation strategy defines how a chromosome is modified. `Pm` controls mutation according to the semantics of the selected operator.

For bit-flip mutation, the procedure is:

1. Iterate over each bit in the chromosome.
2. Generate a random number `r` between 0 and 1.
3. If `r <= Pm`, flip the bit.
4. Otherwise, leave the bit unchanged.

Bit-flip mutation is applicable only to binary chromosomes. The toolbox must reject attempts to configure it with incompatible chromosome representations.

The other mutation operators must likewise validate and respect the representations and encoding constraints they require.

### 3.6. Feasibility Checking After Genetic Operations

After crossover and mutation, the resulting individuals are evaluated and checked for feasibility as needed.

The configured infeasibility handler applies the selected handling approach. Fitness values must be updated whenever the chromosome changes so that selection and replacement use current evaluations.

### 3.7. Replacement

The toolbox supports two replacement methods:

- **Generational Replacement**
- **Steady-State Replacement**

Both implement `ReplacementStrategy`.

The configured strategy determines how the current population is updated using the offspring and any individuals retained from the previous population.

### 3.8. Iteration and Termination

The algorithm repeats the evolutionary process until `maxIterations` is reached.

The general process is:

1. Select parent individuals.
2. Apply crossover according to `Pc`.
3. Apply mutation according to the selected mutation strategy and `Pm`.
4. Evaluate offspring and handle infeasible solutions.
5. Update the population using the selected replacement strategy.
6. Repeat until the stopping criterion is met.

After termination, the algorithm returns a `GAResult` containing the result of the optimization process.

## 4. Design Decisions

### 4.1. Chromosome Representations

The toolbox supports three chromosome representations:

- `BinaryChromosome`
- `IntegerChromosome`
- `FloatChromosome`

All extend the abstract `Chromosome` class.

`ChromosomeFactory` separates chromosome creation from the core GA. The CVRP-specific factory creates chromosomes suitable for representing CVRP candidate solutions.

Not every genetic operator is applicable to every chromosome representation. Operator compatibility must therefore be validated before the algorithm starts.

For example, bit-flip mutation requires binary chromosomes, while order crossover requires an encoding that supports meaningful ordering and permutation operations.

### 4.2. Strategy-Based Design

Selection, crossover, mutation, and replacement are implemented as separate strategies.

This design allows the core algorithm to delegate operations to their configured implementations without hardcoding all possible methods into a single class.

It also makes the toolbox easier to extend with additional strategies.

### 4.3. Problem Independence

The interfaces `FitnessFunction` and `FeasibilityChecker` allow the toolbox to support different optimization problems.

The CVRP application supplies `CVRPFitness` and `CVRPFeasibility`, but other problems can provide their own implementations without rewriting the core GA.

The chromosome factory and genetic operators are also supplied through abstractions, allowing problem-specific representations and compatible strategies to be configured.

### 4.4. Configuration Validation

The toolbox validates its configuration before execution to prevent invalid hyperparameters and incompatible components.

Examples include:

- Rejecting probabilities outside the range [0, 1].
- Rejecting a non-positive population size.
- Rejecting bit-flip mutation when the chromosome representation is not binary.
- Rejecting crossover or mutation operators whose encoding requirements are not satisfied.

These checks help prevent incorrect configurations and provide clear errors before the algorithm begins.

### 4.5. Infeasibility Handling

Penalty-based handling was selected instead of automatically discarding infeasible individuals.

The penalty calculation must be consistent with the optimization objective and the fitness values used by the selection and replacement mechanisms.

## 5. Project Structure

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
│   │   └── GAResult.java
│   │
│   ├── problem/
│   │   ├── FitnessFunction.java
│   │   └── FeasibilityChecker.java
│   │
│   ├── selection/
│   │   ├── SelectionStrategy.java
│   │   ├── TournamentSelection.java
│   │   └── RouletteWheelSelection.java
│   │
│   ├── crossover/
│   │   ├── CrossoverStrategy.java
│   │   ├── MultiPointCrossover.java
│   │   └── OrderCrossover.java
│   │
│   ├── mutation/
│   │   ├── MutationStrategy.java
│   │   ├── BitFlipMutation.java
│   │   ├── SwapMutation.java
│   │   └── UniformMutation.java
│   │
│   ├── replacement/
│   │   ├── ReplacementStrategy.java
│   │   ├── GenerationalReplacement.java
│   │   └── SteadyStateReplacement.java
│   │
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

## 6. Implementation Notes

- Default hyperparameter values should be defined centrally in `GAConfig`.
- Custom hyperparameters should override defaults only when explicitly supplied in code.
- Operator compatibility must be checked before running the algorithm.
- Fitness evaluation and penalty application must remain consistent with the minimization objective.
- `GeneticAlgorithm` should coordinate the evolutionary process without containing CVRP-specific logic.
- `Main` should configure and execute the CVRP application and display its result.
