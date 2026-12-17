package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;

public class Negation extends Unary {
    public Negation(SymbolicExpression arg) {
        super(arg);
    }

    public String getName() {
        return "-";
    }

    @Override 
    public String toString() {
        if (this.getPriority() > this.getArg().getPriority()) {
            return "-(" + this.getArg() + ")"; 
        }
        return "-" + this.getArg();
    }

    public boolean equals(Object other) {
        if (other instanceof Negation) {
            return equals((Negation) other); 
        }
        return false; 
    }
    
    public boolean equals(Negation other) {
        return this.getArg().equals(other.getArg()); 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
