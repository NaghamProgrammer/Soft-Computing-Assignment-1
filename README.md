src/
├── ga/
│   ├── core/
│   │   ├── Chromosome.java              (abstract)
│   │   ├── BinaryChromosome.java
│   │   ├── IntegerChromosome.java
│   │   ├── FloatChromosome.java
│   │   ├── ChromosomeFactory.java       (interface)
│   │   ├── Population.java
│   │   ├── GAConfig.java
│   │   ├── GeneticAlgorithm.java        (template method)
│   │   └── GAResult.java
│   ├── problem/
│   │   ├── FitnessFunction.java         (interface)
│   │   └── FeasibilityChecker.java      (interface)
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
│   │   └── InversionMutation.java
│   ├── replacement/
│   │   ├── ReplacementStrategy.java
│   │   ├── GenerationalElitismReplacement.java
│   │   └── MuPlusLambdaReplacement.java
│   └── infeasible/
│       ├── InfeasibilityHandler.java
│       ├── PenaltyHandler.java
│       └── RepairHandler.java
├── cvrp/
│   ├── CVRPInstance.java
│   ├── CVRPDecoder.java
│   ├── CVRPFitness.java
│   ├── CVRPFeasibility.java
│   ├── CVRPChromosomeFactory.java
│   ├── CVRPRepair.java
│   ├── CVRPSolutionPrinter.java
│   └── Main.java
└── demo/
    ├── OneMaxDemo.java                  (binary)
    └── SphereDemo.java                  (floating point)
