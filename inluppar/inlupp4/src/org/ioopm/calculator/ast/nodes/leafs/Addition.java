package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Binary;
import org.ioopm.calculator.visitor.Visitor;

public class Addition extends Binary {
    public Addition(SymbolicExpression lhs, SymbolicExpression rhs) {
        super(lhs, rhs);
    }

    public String getName() {
        return "+";
    }

    @Override
    public int getPriority() {
        return 70;
    }

    public boolean equals(Object other) {
        if (!(other instanceof Addition)) {
            return false;
        }
        return this.equals((Addition) other);
    }

    public boolean equals(Addition other) {
        return this.getLhs().equals(other.getLhs()) && this.getRhs().equals(other.getRhs());
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
