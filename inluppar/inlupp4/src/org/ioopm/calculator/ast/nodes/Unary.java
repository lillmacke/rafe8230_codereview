package org.ioopm.calculator.ast.nodes;

import org.ioopm.calculator.ast.SymbolicExpression;

public abstract class Unary extends SymbolicExpression {
    private SymbolicExpression arg; 
    public Unary(SymbolicExpression arg) {
        super();
        this.arg = arg; 
    }

    public int getPriority() {
        return 90;
    }

    public SymbolicExpression getArg() {
        return this.arg;
    }

    public String toString() {
        String s = this.getName() + " ";
        if (this.getPriority() > this.arg.getPriority()) {
            return s + "(" + this.arg + ")";
        }
        return s + this.arg;
    }
}