// Prints the Abstract Syntax Tree (AST)
// produced by the river-language parser.

import java.util.List;

public class AstPrinter implements Stmt.Visitor<String>, Expr.Visitor<String> {

    // Prints the complete program.
    String print(List<Stmt> statements) {

        StringBuilder builder = new StringBuilder();

        // Visit every top-level statement in the program.
        for (Stmt statement : statements) {
            builder.append(statement.accept(this));
            builder.append("\n");
        }

        return builder.toString();
    }

    
    // Statement visitors


    // Prints a river declaration.
    //
    // Example:
    // river blue;
    //
    // becomes something like:
    // River blue
    @Override
    public String visitRiverDeclarationStmt(Stmt.RiverDeclaration stmt) {

        StringBuilder builder = new StringBuilder();

        builder.append("River ");
        builder.append(stmt.name.lexeme);

        // If the river has statements inside its body,
        // print those statements underneath it.
        for (Stmt bodyStatement : stmt.body) {
            builder.append("\n  ");
            builder.append(bodyStatement.accept(this));
        }

        return builder.toString();
    }

    // Prints an add statement.
    //
    // Example:
    // add blue;
    //
    // becomes:
    // Add blue
    @Override
    public String visitAddStmt(Stmt.Add stmt) {

        return "Add " + stmt.riverExpression.accept(this);
    }

    // Prints a rainfall statement.
    //
    // Examples:
    // rainfall;
    // rainfall 20;
    @Override
    public String visitRainfallStmt(Stmt.Rainfall stmt) {
    
      String result = "Rainfall " + stmt.riverName.lexeme + " " + stmt.amount.literal;
      if (!stmt.dailyAmounts.isEmpty()) {
          for (int i = 1; i < stmt.dailyAmounts.size(); i++) {
              result += ", " + stmt.dailyAmounts.get(i).literal;
          }
      } else if (stmt.duration != null) {
          result += " for " + stmt.duration.literal;
      }
      return result;
    }

 
    @Override
    public String visitFlowStmt(Stmt.Flow stmt) {
        return "Flow " + stmt.amount.lexeme + " to " + stmt.destination.lexeme;
    }

    
    // Prints a split declaration.
    //
    // Example:
    //
    // split main {
    //     blue 30%;
    //     green 70%;
    // }
    @Override
    public String visitSplitDeclarationStmt(
            Stmt.SplitDeclaration stmt) {

        StringBuilder builder = new StringBuilder();

        builder.append("Split ");
        builder.append(stmt.source.lexeme);

        // Print each branch of the split.
        for (Stmt.SplitBranch branch : stmt.branches) {
            builder.append("\n  ");
            builder.append(branch.name.lexeme);
            builder.append(" ");
            builder.append(branch.percentage.lexeme);
            builder.append("%");
        }

        return builder.toString();
    }


    // Expression visitors
 
    // Prints a reference to one river.
    //
    // Example:
    // blue
    @Override
    public String visitRiverReferenceExpr(
            Expr.RiverReference expr) {

        return expr.name.lexeme;
    }

    // Prints a combination of rivers.
    //
    // Example:
    // blue + green
    //
    // becomes:
    // (blue + green)
    @Override
    public String visitCombineExpr(Expr.Combine expr) {

        return "("
                + expr.left.accept(this)
                + " + "
                + expr.right.accept(this)
                + ")";
    }

    @Override
public String visitCatchmentStmt(Stmt.Catchment stmt) {
    return "Catchment " + stmt.riverName.lexeme
        + " " + stmt.area.literal;
}
@Override
public String visitDamDeclarationStmt(Stmt.DamDeclaration stmt) {
    return "DamDeclaration " + stmt.name.lexeme;
}
@Override
public String visitSimulateStmt(Stmt.Simulate stmt) {
    return "Simulate " + stmt.days.lexeme + " days";
}
}
