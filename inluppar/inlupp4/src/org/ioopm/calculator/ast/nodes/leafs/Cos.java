package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;

public class Cos extends Unary {
    public Cos(SymbolicExpression arg) {
        super(arg); 
    }

    public String getName() {
        return "Cos";
    }

    public String toString() {
        return super.toString();
    }

    public boolean equals(Object other) {
        if (other instanceof Cos) {
            return equals((Cos) other); 
        }
        return false; 
    }
    
    public boolean equals(Cos other) {
        return this.getArg().equals(other.getArg()); 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
