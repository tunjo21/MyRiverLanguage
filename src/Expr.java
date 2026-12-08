//chapter - 5 - expressions

abstract class Expr {

    interface Visitor<R> {
        R visitRiverReferenceExpr(RiverReference expr);
        R visitCombineExpr(Combine expr);
    }

    abstract <R> R accept(Visitor<R> visitor); //according to ch-5 every expression must accept visitor

    // RiverReference - Represents a reference to another river.
    static class RiverReference extends Expr {
        final Token name;
        RiverReference(Token name) {
            this.name = name;
        }
        
        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitRiverReferenceExpr(this);

        }
    }

    //combine:
    //green+yellow or green+yellow+red
    static class Combine extends Expr {
        final Expr left;
        final Token operator;
        final Expr right;

        Combine(Expr left, Token operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitCombineExpr(this);

        }

    }
}
