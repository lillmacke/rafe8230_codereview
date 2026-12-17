package org.ioopm.calculator.ast;
import org.ioopm.calculator.visitor.Visitor;

public abstract class SymbolicExpression {
    private int defaultPriority;
    
    public SymbolicExpression() { this.defaultPriority = 100; }

    public boolean isConstant() { return false; }
    public boolean isCommand() { return false;  }

    public int getPriority() { return this.defaultPriority;}

    public String getName() {
        throw new RuntimeException("getName() called on expression with no operator");  
    }

    public double getValue() {
        throw new RuntimeException("getValue called on non constant"); 
    }

    public boolean isVariable() {
        return false; 
    }

    public boolean isConditional() {
        return false;
    }

    public boolean isNamedConstant() {
        return false; 
    }
    public abstract SymbolicExpression accept(Visitor v); 
}