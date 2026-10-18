# Genetic Algorithm Toolbox and CVRP Solver

## 1. Project Overview

This project implements a modular, object-oriented Genetic Algorithm (GA) toolbox in Java and demonstrates its use by solving the Capacitated Vehicle Routing Problem (CVRP).

The project consists of two main parts:

- **GA Toolbox:** A reusable library that supports different chromosome representations, selection methods, crossover methods, mutation methods, replacement methods, and infeasibility handling.
- **CVRP Solver:** An application that uses the GA toolbox to find a feasible CVRP solution with a low total routing cost.

The GA toolbox is independent of CVRP-specific logic. Problem-specific behavior, including chromosome creation, fitness evaluation, and feasibility checking, is supplied through appropriate interfaces and implementations.

The toolbox also validates its configuration to prevent incompatible combinations of chromosome representations and genetic operators.

## 2. Program Execution and Configuration

The program does not require interactive menus. The CVRP application configures and executes the GA toolbox through code, then displays the resulting CVRP solution.

### 2.1. Hyperparameter Configuration

The toolbox provides default hyperparameter values through `GAConfig`. Users can override these values by explicitly specifying custom values in their code. Any hyperparameter not explicitly configured uses its default value.

The following default values are based on the typical values mentioned in Lecture 2, Slide 10.

| Hyperparameter | Default value | Description |
|---|---:|---|
| `popSize` | 50 | Number of individuals in the population |
| `Pc` | 0.9 | Crossover probability |
| `Pm` | 0.05 | Mutation probability |
| `maxIterations` | To be defined | Maximum number of iterations before termination |

The default value of `maxIterations` must be established during implementation.

The toolbox validates hyperparameters before execution. For example, probabilities must be within the range [0, 1], and population size must be positive.

### 2.2. Running the CVRP Solver

The CVRP application configures the GA toolbox using its problem-specific components:

- `CVRPChromosomeFactory` creates chromosomes appropriate for the CVRP representation.
- `CVRPFitness` evaluates candidate solutions.
- `CVRPFeasibility` checks whether candidate solutions satisfy the CVRP constraints.

The application also configures the selection, crossover, mutation, replacement, and infeasibility-handling strategies.

The user does not need to choose these components through a menu. They are configured in the application's code.

Other optimization problems can reuse the toolbox by providing their own chromosome factory, fitness function, feasibility checker, and compatible genetic operators.

### 2.3. Displaying the Result

After the GA terminates, `Main` uses `CVRPSolutionPrinter` to display the resulting CVRP solution.

The output should include the routes, total routing cost, and feasibility status as appropriate.

The objective is to find a feasible solution with a low total routing cost.

## 3. Under-the-Hood Genetic Algorithm Flow

### 3.1. Configuration and Initialization

1. Read the hyperparameters from `GAConfig`, using defaults for any values not explicitly specified.
2. Receive the chromosome factory, fitness function, feasibility checker, and selected strategies.
3. Validate the hyperparameters and verify that the selected crossover and mutation operators support the chromosome representation.
4. Check any additional requirements of the configured operators, such as valid permutation encoding for order crossover.
5. Generate an initial population of `popSize` random individuals using the chromosome factory.
6. Evaluate the initial population and handle infeasible individuals using the configured infeasibility handler.

If the configuration is invalid, the toolbox should report a clear error before the evolutionary process begins.

### 3.2. Selection

The toolbox supports two selection methods:

- **Roulette Wheel Selection**
- **Tournament Selection**

Both implement `SelectionStrategy`. The core GA delegates individual selection to the configured strategy.

Selection must account for the minimization objective when interpreting fitness values.

### 3.3. Crossover

The toolbox supports two crossover methods:

- **Multi-point Crossover**
- **Order Crossover**

Both implement `CrossoverStrategy`.

The crossover probability `Pc` determines whether crossover is performed. The selected strategy defines how parent chromosomes produce offspring.

The `CrossoverStrategy` interface includes a `supports(...)` method that declares whether the operator supports the configured chromosome representation.

Before execution, the GA checks this compatibility. The crossover implementation should also perform runtime checks to prevent invalid calls.

Compatibility includes operator-specific requirements. For example, order crossover requires an appropriate permutation-based encoding; merely using an integer chromosome does not guarantee that the encoding is valid for order crossover.

### 3.4. Feasibility and Penalty Handling

Infeasible individuals are handled through a penalty-based approach rather than automatically being discarded.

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

The `MutationStrategy` interface includes a `supports(...)` method that declares whether the operator supports the configured chromosome representation.

Before execution, the GA checks this compatibility. Each mutation implementation should also perform runtime checks to protect against invalid calls.

For bit-flip mutation, the procedure is:

1. Iterate over each bit in the chromosome.
2. Generate a random number `r` between 0 and 1.
3. If `r <= Pm`, flip the bit.
4. Otherwise, leave the bit unchanged.

Bit-flip mutation requires a binary chromosome. The toolbox must reject attempts to configure it with an integer or floating-point chromosome.

Other mutation operators must respect their own representation and encoding requirements.

### 3.6. Operator Compatibility Validation

The toolbox must prevent incompatible genetic operators from being used with a chromosome representation they do not support.

The intended design is:

- Keep the abstract `Chromosome` class and its `BinaryChromosome`, `IntegerChromosome`, and `FloatChromosome` subclasses.
- Add a `supports(...)` method to `MutationStrategy` and `CrossoverStrategy`.
- Validate the configured operators in `GeneticAlgorithm` before generating the initial population.
- Include runtime checks inside individual operators as a second line of defense.
- Validate additional encoding requirements when necessary, such as permutation validity for order crossover.

An optional `OperatorCompatibilityValidator` class can centralize the compatibility checks. It can be placed in `ga.core` and called by `GeneticAlgorithm`.

A `ChromosomeType` enum may be introduced if useful for representing the supported chromosome types. However, the enum is not required if compatibility can be handled clearly through the existing class hierarchy and interfaces.

These checks should produce clear exceptions describing the incompatible operator and chromosome representation.

### 3.7. Feasibility Checking After Genetic Operations

After crossover and mutation, the resulting individuals are evaluated and checked for feasibility as needed.

The configured infeasibility handler applies the selected handling approach. Fitness values must be updated whenever chromosomes change so that selection and replacement use current evaluations.

### 3.8. Replacement

The toolbox supports two replacement methods:

- **Generational Replacement**
- **Steady-State Replacement**

Both implement `ReplacementStrategy`.

The configured strategy determines how the current population is updated using offspring and individuals retained from the previous population.

### 3.9. Iteration and Termination

The algorithm repeats the evolutionary process until `maxIterations` is reached.

The general process is:

1. Select parent individuals.
2. Apply crossover according to `Pc`.
3. Apply mutation according to the selected mutation strategy and `Pm`.
4. Evaluate offspring and handle infeasible solutions.
5. Update the population using the selected replacement strategy.
6. Repeat until the stopping criterion is met.

After termination, the algorithm returns a `GAResult` containing the optimization result.

## 4. Design Decisions

### 4.1. Chromosome Representations

The toolbox supports three chromosome representations:

- `BinaryChromosome`
- `IntegerChromosome`
- `FloatChromosome`

All extend the abstract `Chromosome` class.

`ChromosomeFactory` separates chromosome creation from the core GA. The CVRP-specific factory creates chromosomes suitable for representing CVRP candidate solutions.

Not every genetic operator is applicable to every representation. The toolbox therefore validates operator compatibility before execution and performs runtime checks inside the operators.

Representation type alone may not guarantee compatibility. For example, order crossover requires valid permutation-based chromosomes, not just arbitrary integer sequences.

### 4.2. Strategy-Based Design

Selection, crossover, mutation, and replacement are implemented as separate strategies.

This design allows the core algorithm to delegate operations to their configured implementations without hardcoding all possible methods into a single class.

The `supports(...)` methods in the crossover and mutation interfaces allow the toolbox to verify compatibility before the algorithm starts.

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
- Rejecting crossover or mutation operators when their representation or encoding requirements are not satisfied.

These checks help detect invalid configurations early and provide clear error messages.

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
│   │   ├── GAResult.java
│   │   └── OperatorCompatibilityValidator.java  (optional)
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

- Define default hyperparameter values centrally in `GAConfig`.
- Allow explicitly supplied values to override defaults.
- Validate hyperparameters and operator compatibility before running the algorithm.
- Include runtime checks inside mutation and crossover implementations.
- Check operator-specific encoding requirements, especially permutation validity for order crossover.
- Keep `GeneticAlgorithm` independent of CVRP-specific logic.
- Keep `Main` responsible for configuring and executing the CVRP application and displaying its result.
- Define the default `maxIterations` value before finalizing the implementation.
