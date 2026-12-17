package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;
public class Exp extends Unary {
    public Exp(SymbolicExpression arg) {
        super(arg); 
    }
    public String getName() {
        return "Exp";
    }

    public String toString() {
        return super.toString();
    }

    public boolean equals(Object other) {
        if (other instanceof Exp) {
            return equals((Exp) other); 
        }
        return false; 
    }
    
    public boolean equals(Exp other) {
        return this.getArg().equals(other.getArg()); 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
