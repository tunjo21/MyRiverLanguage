import java.util.List;
import java.util.Map;
import java.util.ArrayList;

// Executes the statements produced by our Parser.
// Uses the Visitor pattern from Crafting Interpreters, Chapter 5.
public class Interpreter implements Stmt.Visitor<Void>, Expr.Visitor<Double> {

    private final Environment environment = new Environment();

    private final List<Stmt.Rainfall> rainfallInstructions = new ArrayList<>();// Stores all rainfall instructions to be executed after the river declarations.
    private final List<Stmt.RiverDeclaration> riverDeclarations = new ArrayList<>();// Stores all river declarations to be executed first, before any other statements.
    private final List<Stmt> otherStatements = new ArrayList<>();// Stores all other statements to be executed after the river declarations.
    private final List<Stmt.SplitDeclaration> splitInstructions = new ArrayList<>();// Stores all split instructions to be executed after the river declarations.
    private final List<Stmt.DamDeclaration> damDeclarations = new ArrayList<>();// Stores all dam declarations to be executed after the river declarations.
    private final Map<String, Dam> dams = new java.util.LinkedHashMap<>(); // Stores all dam objects for easy access by name.
    private int simulationDays = 0;
    private boolean explicitSimulationLength = false;

    // Keeps track of which river we are currently executing.
    private String currentRiver;

    // Starts executing all parsed statements.
    public void interpret(List<Stmt> statements) {

    // First, prepare the rivers and collect rainfall instructions.
   for (Stmt statement : statements) {

    if (statement instanceof Stmt.RiverDeclaration) {

        riverDeclarations.add((Stmt.RiverDeclaration) statement);

    } else if (statement instanceof Stmt.Rainfall) {

        Stmt.Rainfall rainfall = (Stmt.Rainfall) statement;

        rainfallInstructions.add(rainfall);

        int duration = 1;

        if (rainfall.duration != null) {
            duration = ((Number) rainfall.duration.literal).intValue();
        }

        if (duration <= 0) {
            throw new RuntimeException(
                "Rainfall duration must be positive."
            );
        }

        if (!explicitSimulationLength) {
            int rainfallDays = rainfall.dailyAmounts.isEmpty()
                ? duration : rainfall.dailyAmounts.size();
            simulationDays = Math.max(simulationDays, rainfallDays);
        }

    } else if (statement instanceof Stmt.SplitDeclaration) {

        splitInstructions.add((Stmt.SplitDeclaration) statement);

    } else if (statement instanceof Stmt.Simulate) {

        if (explicitSimulationLength) {
            throw new RuntimeException("Only one simulate declaration is allowed.");
        }
        int days = ((Number) ((Stmt.Simulate) statement).days.literal).intValue();
        if (days <= 0 || days != ((Number) ((Stmt.Simulate) statement).days.literal).doubleValue()) {
            throw new RuntimeException("Simulation days must be a positive whole number.");
        }
        simulationDays = days;
        explicitSimulationLength = true;

    } else {

            otherStatements.add(statement);
    }
}


// Also collect rainfall statements written inside river declarations.
for (Stmt.RiverDeclaration river : riverDeclarations) {

    for (Stmt bodyStatement : river.body) {

        if (bodyStatement instanceof Stmt.Rainfall) {

            Stmt.Rainfall rainfall = (Stmt.Rainfall) bodyStatement;

            rainfallInstructions.add(rainfall);

            int duration = 1;

            if (rainfall.duration != null) {
                duration = ((Number) rainfall.duration.literal).intValue();
            }

            if (duration <= 0) {
                throw new RuntimeException(
                    "Rainfall duration must be positive."
                );
            }

            if (!explicitSimulationLength) {
                int rainfallDays = rainfall.dailyAmounts.isEmpty()
                    ? duration : rainfall.dailyAmounts.size();
                simulationDays = Math.max(simulationDays, rainfallDays);
            }
        }
    }
}

    // First, initialise every river.
for (Stmt.RiverDeclaration river : riverDeclarations) {

    double initialFlow = 0;

    if (river.initialFlow != null) {
        initialFlow =
            ((Number) river.initialFlow.literal).doubleValue();
    }

    environment.define(river.name.lexeme, initialFlow);
}

    // Now execute other top-level statements.
    // All rivers have been created, so catchment declarations can find them.
    for (Stmt statement : otherStatements) {
        execute(statement);
    }

    // If there are FLOW instructions but no rainfall,
    // run the simulation for one day.
    if (simulationDays == 0) {
        for (Stmt.RiverDeclaration river : riverDeclarations) {
            for (Stmt bodyStatement : river.body) {
                if (bodyStatement instanceof Stmt.Flow) {
                    simulationDays = 1;
                    break;
                }
            }

            if (simulationDays > 0) {
                break;
            }
        }
    }


    // Next, simulate each day.
    for (int day = 1; day <= simulationDays; day++) {

        System.out.println("\n===== DAY " + day + " =====");

        for (Stmt.Rainfall rainfall : rainfallInstructions) {

            double amount = 0.0;
            boolean applyRainfall = false;

            if (!rainfall.dailyAmounts.isEmpty()) {
                if (day <= rainfall.dailyAmounts.size()) {
                    amount = ((Number) rainfall.dailyAmounts.get(day - 1).literal).doubleValue();
                    applyRainfall = true;
                }
            } else {
                int duration = rainfall.duration == null ? 1
                    : ((Number) rainfall.duration.literal).intValue();
                if (day <= duration) {
                    amount = ((Number) rainfall.amount.literal).doubleValue();
                    applyRainfall = true;
                }
            }

            if (applyRainfall) {
                String riverName = rainfall.riverName.lexeme;
                if (amount < 0) {
                    throw new RuntimeException("Rainfall cannot be negative.");
                }
                double catchmentArea = environment.getCatchment(riverName);
                environment.addFlow(riverName, amount * catchmentArea);
            }
        }
        // Recalculate ADD operations and distribute SPLIT operations every day.
        executeDailyRiverAdditions();
        for (Stmt.SplitDeclaration split : splitInstructions) {
            execute(split);
        }

        // Execute FLOW statements every simulation day.
        executeDailyRiverOperations();
        executeDailyDamOperations(); // Execute dam operations every simulation day.
        // Display the river flows for this day.
        printResults();
    }

    if (simulationDays == 0) {
        printResults();
    }
}

    // Executes one statement.
    private void execute(Stmt statement) {
        statement.accept(this);
    }

    // Executes the operations inside every river.

// Executes ADD statements once during initialisation.
private void executeDailyRiverAdditions() {

    for (Stmt.RiverDeclaration river : riverDeclarations) {

        String previousRiver = currentRiver;
        currentRiver = river.name.lexeme;

        for (Stmt bodyStatement : river.body) {

            if (bodyStatement instanceof Stmt.Add) {
                execute(bodyStatement);
            }
        }

        currentRiver = previousRiver;
    }
}


// Executes FLOW statements during every simulation day.

// Executes FLOW statements during every simulation day.
private void executeDailyRiverOperations() {

    // Phase 1: Record the water available in every riverat the beginning of the day.
    Map<String, Double> remainingWater = new java.util.HashMap<>();
    Map<String, Double> netChanges = new java.util.HashMap<>();

    for (Map.Entry<String, Double> river :
            environment.getAllRivers().entrySet()) {

        remainingWater.put(river.getKey(), river.getValue());
        netChanges.put(river.getKey(), 0.0);
    }

    // Phase 2: Calculate transfers without changing river levels.
    for (Stmt.RiverDeclaration river : riverDeclarations) {

        String sourceRiver = river.name.lexeme;

        for (Stmt bodyStatement : river.body) {

            if (bodyStatement instanceof Stmt.Flow) {

                Stmt.Flow flow = (Stmt.Flow) bodyStatement;

                double amount =
                    ((Number) flow.amount.literal).doubleValue();

                String destinationRiver = flow.destination.lexeme;

                if (amount < 0) {
                    throw new RuntimeException(
                        "Flow amount cannot be negative."
                    );
                }

                // Check that the destination river exists.
                environment.get(destinationRiver);

                // Calculate the transfer using only water
                // available at the beginning of this day.
                double sourceFlow = remainingWater.get(sourceRiver);

                double actualTransfer = Math.min(amount, sourceFlow);

                // Reserve the transferred water so that
                // multiple flows cannot use it twice.
                remainingWater.put(
                    sourceRiver,
                    sourceFlow - actualTransfer
                );

                // Record the changes without applying them yet.
                netChanges.put(
                    sourceRiver,
                    netChanges.get(sourceRiver) - actualTransfer
                );

                netChanges.put(
                    destinationRiver,
                    netChanges.get(destinationRiver) + actualTransfer
                );

                System.out.println(
                    "Transferred " + actualTransfer
                    + " from " + sourceRiver
                    + " to " + destinationRiver
                );
            }
        }
    }

    // Phase 3: Apply all calculated transfers together.
    for (Map.Entry<String, Double> change :
            netChanges.entrySet()) {

        String riverName = change.getKey();

        double updatedFlow =
            environment.get(riverName) + change.getValue();

        environment.assign(riverName, updatedFlow);
    }
}




private void executeDailyDamOperations() {

    // Store downstream water until every dam has been processed.
    Map<String, Double> downstreamTransfers = new java.util.HashMap<>();

    for (Stmt.DamDeclaration declaration : damDeclarations) {

        String damName = declaration.name.lexeme;
        String sourceRiver = declaration.fromRiver.lexeme;
        String destinationRiver = declaration.toRiver.lexeme;

        Dam dam = dams.get(damName);

        // Collect water from the source river.
        double incomingWater = environment.get(sourceRiver);

        // Remove the incoming water from the source river.
        environment.assign(sourceRiver, 0);

        // Read the dam's current storage level.
        double currentLevel = dam.getWaterLevel();

        double availableWater = currentLevel + incomingWater;

        // Start with the default release fraction.
        double releaseFraction =
            ((Number) declaration.defaultReleaseRate.literal)
                .doubleValue();

        // Check conditional release rules in order.
        for (Stmt.DamDeclaration.DamRule rule : declaration.rules) {

            double threshold =
                ((Number) rule.threshold.literal).doubleValue();

            double conditionValue;

            if (rule.condition.type == TokenType.LEVEL) {
                conditionValue = currentLevel;
            } else {
                conditionValue = incomingWater;
            }

            boolean conditionMet;

            if (rule.operator.type == TokenType.GREATER) {
                conditionMet = conditionValue > threshold;
            } else {
                conditionMet = conditionValue < threshold;
            }

            if (conditionMet) {
                releaseFraction =
                    ((Number) rule.releaseFraction.literal)
                        .doubleValue();
                break;
            }
        }

        // Calculate the requested release.
        double requestedRelease = availableWater * releaseFraction;

        // Process the dam's daily operations.
        double downstreamWater = dam.processDay(
            incomingWater,
            requestedRelease,
            25.0
        );

        // Record downstream water without immediately
        // making it available to another dam.
        double previousTransfer =
            downstreamTransfers.getOrDefault(destinationRiver, 0.0);

        downstreamTransfers.put(
            destinationRiver,
            previousTransfer + downstreamWater
        );

        // Display dam information.
        System.out.println(
            "Dam " + damName
            + " | Inflow: " + incomingWater
            + " | Released: " + dam.getLastReleased()
            + " | Evaporated: " + dam.getLastEvaporated()
            + " | Overflow: " + dam.getLastOverflow()
            + " | Stored: " + dam.getWaterLevel()
        );
    }

    // Apply all downstream transfers after every dam is processed.
    for (Map.Entry<String, Double> transfer :
            downstreamTransfers.entrySet()) {

        environment.addFlow(
            transfer.getKey(),
            transfer.getValue()
        );
    }
}

    @Override
    public Void visitSimulateStmt(Stmt.Simulate stmt) {
        return null; // The simulation length is collected before execution begins.
    }

    // Executes a river declaration.
    @Override
    public Void visitRiverDeclarationStmt(Stmt.RiverDeclaration stmt) {

        double initialFlow = 0;

        // If the river has an initial value, read it.
        if (stmt.initialFlow != null) {
            initialFlow = ((Number) stmt.initialFlow.literal).doubleValue();
        }

        // Store the river and its initial flow.
        environment.define(stmt.name.lexeme, initialFlow);

        // Remember the river we are currently working on.
        String previousRiver = currentRiver;
        currentRiver = stmt.name.lexeme;

        // Execute all instructions inside this river.
        for (Stmt bodyStatement : stmt.body) {
            execute(bodyStatement);
        }

        // Restore the previous river.
        currentRiver = previousRiver;

        return null;
    }

    // Executes an add statement.
    @Override
    public Void visitAddStmt(Stmt.Add stmt) {

        if (currentRiver == null) {
            throw new RuntimeException(
                "An add statement must be inside a river."
            );
        }

        // Calculate the expression, for example north + south.
        double combinedFlow = evaluate(stmt.riverExpression);

        // Update the flow of the current river.
        environment.assign(currentRiver, combinedFlow);

        return null;
    }

    // Evaluates an expression.
    private double evaluate(Expr expression) {
        return expression.accept(this);
    }

    // Gets the flow of a referenced river.
    @Override
    public Double visitRiverReferenceExpr(Expr.RiverReference expr) {
        return environment.get(expr.name.lexeme);
    }

    // Adds the values of two expressions.
    @Override
    public Double visitCombineExpr(Expr.Combine expr) {

        double left = evaluate(expr.left);
        double right = evaluate(expr.right);

        return left + right;
    }

    // Executes rainfall for a river.
   @Override
public Void visitRainfallStmt(Stmt.Rainfall stmt) {

    // Rainfall is collected by interpret() and applied during simulation.
    return null;
}

    // Executes a catchment declaration.
    @Override
    public Void visitCatchmentStmt(Stmt.Catchment stmt) {
        String riverName = stmt.riverName.lexeme;
        double area = ((Number) stmt.area.literal).doubleValue();
        environment.setCatchment(riverName, area);

    System.out.println(
        "Catchment area for " + riverName + ": " + area + " km²"
    );

    return null;
}

    // Flow output will be implemented in a later stage.
    @Override
    public Void visitFlowStmt(Stmt.Flow stmt) {
        
        if (currentRiver == null) {
            throw new RuntimeException(
                "A flow statement must be inside a river."
            );
        }

        double amount = ((Number) stmt.amount.literal).doubleValue(); //get the flow amount from the statement
        String destinationRiver = stmt.destination.lexeme; //get the destination river name from the statement
        double destinationFlow = environment.get(destinationRiver); //get the current flow of the destination river
        double sourceFlow = environment.get(currentRiver); //get the current flow of the source river

        if (amount < 0) {
            throw new RuntimeException(
                "Flow amount cannot be negative."
            );
        }

    double actualTransfer = Math.min(amount, sourceFlow);

        environment.assign(currentRiver, sourceFlow - actualTransfer); //subtract the flow amount from the source river
        environment.assign(destinationRiver, destinationFlow + actualTransfer); //add the flow amount to the destination

        System.out.println("Transfered " + actualTransfer + " from " + currentRiver + " to " + destinationRiver);
        return null;
    }

    // River splitting will be implemented in a later stage.
    // Executes a split declaration once during initialisation.
//
// Example:
// split main {
//     blue 30%;
//     green 70%;
// }
//
// This distributes all the water in the source river
// according to the percentages assigned to each destination river.
    @Override
    public Void visitSplitDeclarationStmt(Stmt.SplitDeclaration stmt) {

        String sourceRiver = stmt.source.lexeme;

        // Check that the source river exists and get its current water.
        double sourceFlow = environment.get(sourceRiver);

        // Calculate the total percentage and validate each branch.
        double totalPercentage = 0;

        for (Stmt.SplitBranch branch : stmt.branches) {

            String destinationRiver = branch.name.lexeme;

            double percentage =
                ((Number) branch.percentage.literal).doubleValue();

            // Percentages cannot be negative or greater than 100.
            if (percentage < 0 || percentage > 100) {
                throw new RuntimeException(
                    "Split percentage must be between 0 and 100: "
                    + destinationRiver
                );
            }

            // A river cannot split water into itself.
            if (destinationRiver.equals(sourceRiver)) {
                throw new RuntimeException(
                    "A river cannot split water into itself: " + sourceRiver
                );
            }

            // Check that the destination river exists.
            environment.get(destinationRiver);

            totalPercentage += percentage;
        }

        // All branch percentages must add up to exactly 100%.
        if (Math.abs(totalPercentage - 100.0) > 0.000001) {
            throw new RuntimeException(
                "Split percentages must add up to 100%. Total: "
                + totalPercentage + "%"
            );
        }

        // Distribute the source river's water among the destination rivers.
        for (Stmt.SplitBranch branch : stmt.branches) {

            String destinationRiver = branch.name.lexeme;

            double percentage =
                ((Number) branch.percentage.literal).doubleValue();

            double distributedWater = sourceFlow * (percentage / 100.0);

            double destinationFlow = environment.get(destinationRiver);

            environment.assign(
                destinationRiver,
                destinationFlow + distributedWater
            );

            System.out.println(
                "Split " + distributedWater + " from "
                + sourceRiver + " to " + destinationRiver
            );
        }

        // All source water has now been distributed.
        environment.assign(sourceRiver, 0);

        return null;
    }

    private void validateReleaseFraction(double fraction, String damName) {
        if (fraction < 0 || fraction > 1) {
            throw new RuntimeException(
                "Dam release fraction must be between 0 and 1: " + damName
            );
        }
    }

    @Override
    public Void visitDamDeclarationStmt(Stmt.DamDeclaration stmt) {

        String damName = stmt.name.lexeme;

            // Check that both rivers exist.
        environment.get(stmt.fromRiver.lexeme);
        environment.get(stmt.toRiver.lexeme);

        // Read the dam parameters.
        double capacity =
            ((Number) stmt.capacity.literal).doubleValue();

        double maxReleaseRate =
            ((Number) stmt.maxReleaseRate.literal).doubleValue();

        // Validate the default release fraction.
        double defaultFraction =
            ((Number) stmt.defaultReleaseRate.literal).doubleValue();

        validateReleaseFraction(defaultFraction, damName);

        // Validate every conditional release fraction.
        for (Stmt.DamDeclaration.DamRule rule : stmt.rules) {
            double fraction =
                ((Number) rule.releaseFraction.literal).doubleValue();

            validateReleaseFraction(fraction, damName);
        }

        // Create and store the dam.
        Dam dam = new Dam(capacity, maxReleaseRate);

        
    if (dams.containsKey(damName)) {
        throw new RuntimeException(
            "Dam already declared: " + damName
        );
    }

    dams.put(damName, dam);
    damDeclarations.add(stmt);

        simulationDays = Math.max(simulationDays, 1);// Ensure at least one day of simulation for dams.

        System.out.println("Dam initialised: " + damName);

        return null;
        }

    // Displays the calculated river flows.
    public void printResults() {

        System.out.println("\n===== RIVER SIMULATION =====");

        for (Map.Entry<String, Double> river :
                environment.getAllRivers().entrySet()) {

            System.out.println(
                "River " + river.getKey() + ": " + river.getValue()
            );
        }
    }
}