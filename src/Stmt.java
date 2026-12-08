//based on ch-5 - STATEMENTS`

abstract class Stmt {
    interface Visitor<R> {
        R visitRiverDeclarationStmt(RiverDeclaration stmt);
        R visitAddStmt(Add stmt);
        R visitRainfallStmt(Rainfall stmt);
        R visitFlowStmt(Flow stmt);
        R visitSplitDeclarationStmt(SplitDeclaration stmt);
        R visitCatchmentStmt(Catchment stmt);
        R visitDamDeclarationStmt(DamDeclaration stmt);
        R visitSimulateStmt(Simulate stmt);
        }

        //ch-5 - every stmt subclass must implement accept() method
        abstract <R> R accept(Visitor<R> visitor);

        // ==
        //RiverDeclaration:
        //river blue or
        // river main{
        //add blue;
        //rainfall 20
        //}
        //==

        static class RiverDeclaration extends Stmt {
            final Token name;
            final Token initialFlow;
            final java.util.List<Stmt> body;

            RiverDeclaration(Token name,Token initialFlow, java.util.List<Stmt> body) {
                this.name = name;
                this.initialFlow = initialFlow;
                this.body = body;
            }
            // Constructor for existing river declarations.
            RiverDeclaration(Token name, java.util.List<Stmt> body) {
                this(name, null, body);
            }

            @Override
            <R> R accept(Visitor<R> visitor) {
                return visitor.visitRiverDeclarationStmt(this);
            }
        }
        
        // Represents the catchment area assigned to a river.
static class Catchment extends Stmt {

    final Token riverName;
    final Token area;

    Catchment(Token riverName, Token area) {
        this.riverName = riverName;
        this.area = area;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
        return visitor.visitCatchmentStmt(this);
    }
}

    static class DamDeclaration extends Stmt {
        final Token name;
        final Token fromRiver;
        final Token toRiver;
        final Token capacity;
        final Token maxReleaseRate;

        final java.util.List<DamRule> rules;
        final Token defaultReleaseRate;

        DamDeclaration(
            Token name,
            Token fromRiver,
            Token toRiver,
            Token capacity,
            Token maxReleaseRate,
            java.util.List<DamRule> rules,
            Token defaultReleaseRate
        ) {
            this.name = name;
            this.fromRiver = fromRiver;
            this.toRiver = toRiver;
            this.capacity = capacity;
            this.maxReleaseRate = maxReleaseRate;
            this.rules = rules;
            this.defaultReleaseRate = defaultReleaseRate;
        }
        
        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitDamDeclarationStmt(this);
        }

        static class DamRule {
            final Token condition;
            final Token operator;
            final Token threshold;
            final Token releaseFraction;

           DamRule(
            Token condition, 
            Token operator, 
            Token threshold, 
            Token releaseFraction) {
                this.condition = condition;
                this.operator = operator;
                this.threshold = threshold;
                this.releaseFraction = releaseFraction;
            }

        }}



        // ==
        //Add:
        //add blue
        //add blue + green;
        //the expression contains the river(s) vbeing added
        //==

        static class Add extends Stmt {
            final Expr riverExpression;
            Add (Expr riverExpression) {
                this.riverExpression = riverExpression;

            }

            @Override 
            <R> R accept(Visitor<R> visitor) {
                return visitor.visitAddStmt(this);
            }
        }

        
        // ==
        //Rainfall:
        //rainfall; 
        //or rainfall 20;
        //the ammount is optional
        //==



        static class Rainfall extends Stmt {
            final Token riverName;
            final Token amount;
            final Token duration;
            final java.util.List<Token> dailyAmounts;

            Rainfall(Token riverName, Token amount, Token duration) {
                this(riverName, amount, duration, new java.util.ArrayList<>());
            }

            Rainfall(Token riverName, Token amount, Token duration, java.util.List<Token> dailyAmounts) {
                this.riverName = riverName;
                this.amount = amount;
                this.duration = duration;
                this.dailyAmounts = dailyAmounts;
            }

            @Override
            <R> R accept(Visitor<R> visitor) {
                return visitor.visitRainfallStmt(this);
            }
        }

        // ==
        //Flow:
        //river main {
        //  add north + south;
        //  flow 10;
        // }
        //==

        static class Flow extends Stmt {
            final Token amount;
            final Token destination;

            Flow(Token amount, Token destination) {
                this.amount = amount;
                this.destination = destination;
            }

            @Override
            <R> R accept(Visitor<R> visitor) {
            return visitor.visitFlowStmt(this);
            }
        }
        
        static class Simulate extends Stmt {
            final Token days;
            Simulate(Token days) { this.days = days; }
            @Override
            <R> R accept(Visitor<R> visitor) { return visitor.visitSimulateStmt(this); }
        }

        // ==
        //SplitBranch:
        //represent one line of a split declaration
        //example: blue 30%
        //==

        static class SplitBranch {
            final Token name;
            final Token percentage;

            SplitBranch(Token name, Token percentage) {
                this.name = name;
                this.percentage = percentage;
            }
        }

        
        // ==
        //SplitDeclaration:
        //split main {
        //blue 30%
        //green 70%
        //}
        //==

        static class SplitDeclaration extends Stmt {
            final Token source;
            final java.util.List<SplitBranch> branches;

            SplitDeclaration(Token source, java.util.List<SplitBranch> branches) {
                this.source = source;
                this.branches = branches;
            }

            @Override
            <R> R accept(Visitor<R> visitor) {
                return visitor.visitSplitDeclarationStmt(this);
            }
        }

}