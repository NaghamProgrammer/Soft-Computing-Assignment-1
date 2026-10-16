# Genetic Algorithm Toolbox and CVRP Solver

## 1. Project Overview

This project implements a modular, object-oriented Genetic Algorithm (GA) toolbox and uses it to solve the Capacitated Vehicle Routing Problem (CVRP).

The project is divided into two main parts:

- **GA Toolbox:** A reusable implementation of the Genetic Algorithm that supports different chromosome representations, selection methods, crossover methods, mutation methods, replacement methods, and infeasibility handling.
- **CVRP Solver:** A problem-specific implementation that uses the GA toolbox to find a feasible solution with a low total routing cost.

The core GA is designed to be independent of CVRP. Problem-specific behavior, such as fitness evaluation and feasibility checking, is supplied through interfaces rather than hardcoded into the algorithm.

## 2. User Flow

When the program is executed, the user interacts with the CVRP application through the console.

### Step 1: Configure GA Hyperparameters

The program asks whether the user wants to use the default hyperparameters or configure them manually.

- **Use defaults:** The program uses the default values defined in `GAConfig`.
- **Customize:** The program asks the user to enter the desired hyperparameter values.

The following default values are based on the typical values mentioned in Lecture 2, Slide 10:

| Hyperparameter | Default value | Description |
|---|---:|---|
| `popSize` | 50 | Number of individuals in the population |
| `Pc` | 0.9 | Crossover probability |
| `Pm` | 0.05 | Mutation probability |
| `maxIterations` | To be decided | Maximum number of iterations before termination |

The custom values should be validated before the algorithm starts.

### Step 2: Run the CVRP Solver

The program configures the GA with the CVRP-specific components:

- `CVRPChromosomeFactory` for creating CVRP chromosomes.
- `CVRPFitness` for evaluating solutions.
- `CVRPFeasibility` for checking whether solutions satisfy the CVRP constraints.

The user does not need to choose or implement these functions through the menu. They are supplied by the CVRP application.

The GA toolbox remains reusable because its core algorithm accepts fitness and feasibility implementations through interfaces.

### Step 3: Display the Result

After the GA terminates, the program uses the CVRP solution representation and `CVRPSolutionPrinter` to display the resulting solution.

The output should communicate the routes and their associated routing cost, along with the feasibility of the solution as appropriate.

The objective is to find a high-quality feasible CVRP solution with a low total routing cost.

## 3. Under-the-Hood Genetic Algorithm Flow

This section describes the intended execution flow inside the GA toolbox.

### 3.1. Configuration and Initialization

1. Read the configured hyperparameters from `GAConfig`.
2. Receive the chromosome factory, fitness function, feasibility checker, and selected strategies.
3. Generate the initial population of `popSize` random individuals using the chromosome factory.
4. Evaluate the initial population using the supplied fitness function and check feasibility.

### 3.2. Selection

Two selection methods are available:

- **Roulette Wheel Selection**
- **Tournament Selection**

The selected method is implemented through `SelectionStrategy`. The core GA delegates selection to the configured strategy.

### 3.3. Crossover

Two crossover methods are available:

- **Multi-point Crossover**
- **Order Crossover**

The selected method is implemented through `CrossoverStrategy`.

The crossover probability `Pc` determines whether crossover is performed. The specific crossover operation is handled by the selected crossover implementation.

### 3.4. Feasibility Checking and Penalty Handling

After crossover, the resulting individuals are checked for feasibility.

We chose penalty-based handling instead of discarding infeasible solutions.

**Reason for this choice:**

- Discarding infeasible individuals can shrink the population.
- Penalty-based handling allows infeasible individuals to remain in the population, although their penalized fitness may reduce their chances of selection.
- Infeasible individuals may become feasible in subsequent generations through crossover or mutation.

`InfeasibilityHandler` defines the abstraction for handling infeasible individuals, and `PenaltyHandler` implements the chosen approach.

The exact penalty formula still needs to be defined. Fitness evaluation and penalty application must be consistent with the optimization objective, which is to minimize CVRP routing cost.

### 3.5. Mutation

Three mutation methods are available:

- **Bit-flip Mutation**
- **Swap Mutation**
- **Uniform Mutation**

The selected method is implemented through `MutationStrategy`.

For bit-flip mutation, the intended procedure is:

1. Iterate over each bit in the chromosome.
2. Generate a random number `r` between 0 and 1.
3. If `r <= Pm`, flip the bit.
4. Otherwise, leave the bit unchanged.

`Pm` is the probability of mutation for an individual bit in this procedure. The implementation details of the other mutation methods are handled by their respective classes.

### 3.6. Feasibility Checking After Mutation

After mutation, check the resulting individuals for feasibility and apply the penalty approach to infeasible solutions.

This check is necessary because mutation may change whether an individual satisfies the problem's constraints.

### 3.7. Replacement

Two replacement methods are available:

- **Generational Replacement**
- **Steady-State Replacement**

Both implement `ReplacementStrategy`.

The selected strategy determines how the population is updated. The details of which individuals are retained or replaced belong to the corresponding replacement implementation.

### 3.8. Iteration and Termination

The algorithm repeats the evolutionary process until `maxIterations` is reached.

The intended loop is:

1. Select individuals.
2. Apply crossover.
3. Check feasibility and handle infeasible offspring.
4. Apply mutation.
5. Check feasibility and handle infeasible offspring again.
6. Replace individuals in the population.
7. Continue until the stopping criterion is met.

Fitness evaluation must be performed whenever needed so that the fitness values used by selection and replacement reflect the current individuals and the selected penalty approach.

After termination, the algorithm returns a `GAResult`.

The exact placement of fitness evaluation and penalty application should be finalized during implementation to avoid redundant evaluations or using outdated fitness values.

## 4. Design Decisions

### 4.1. Chromosome Representations

The toolbox supports three chromosome representations:

- `BinaryChromosome`
- `IntegerChromosome`
- `FloatChromosome`

All extend the abstract `Chromosome` class.

`ChromosomeFactory` separates chromosome creation from the core GA. The CVRP-specific factory is responsible for creating chromosomes appropriate for the CVRP representation.

The implementation must ensure that the selected crossover and mutation strategies are compatible with the chromosome representations they operate on.

### 4.2. Strategy-Based Design

Selection, crossover, mutation, and replacement are implemented as separate strategies.

This allows the core algorithm to delegate each operation to its configured implementation instead of containing all possible methods in one class.

### 4.3. Problem Independence

The interfaces `FitnessFunction` and `FeasibilityChecker` allow the GA to work with different optimization problems.

The CVRP implementation supplies `CVRPFitness` and `CVRPFeasibility`, but other problem-specific implementations can be provided without rewriting the core GA.

The GA itself does not need to know how a particular problem calculates fitness or checks its constraints.

### 4.4. Infeasibility Handling

Penalty-based handling was selected to avoid shrinking the population by discarding infeasible individuals.

The penalty calculation must be defined in a way that is consistent with the fitness objective and selection mechanism.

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
