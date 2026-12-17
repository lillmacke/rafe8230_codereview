package org.ioopm.calculator.ast.nodes;

import org.ioopm.calculator.ast.SymbolicExpression;

public abstract class Atom extends SymbolicExpression {
    @Override 
    public int getPriority() { 
        return 100; 
    }
}
