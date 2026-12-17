package org.ioopm.calculator.ast.nodes;

import org.ioopm.calculator.ast.SymbolicExpression;

public abstract class Command extends SymbolicExpression {
    public boolean isCommand() { return true; } 
}
