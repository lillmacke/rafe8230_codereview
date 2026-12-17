package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;

public class Sin extends Unary {
    public Sin(SymbolicExpression arg) {
        super(arg); 
    }
    public String getName() {
        return "Sin";
    }
    public String toString() {
        return super.toString();
    }

    public boolean equals(Object other) {
        if (other instanceof Sin) {
            return equals((Sin) other); 
        }
        return false; 
    }
    
    public boolean equals(Sin other) {
        return this.getArg().equals(other.getArg()); 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
