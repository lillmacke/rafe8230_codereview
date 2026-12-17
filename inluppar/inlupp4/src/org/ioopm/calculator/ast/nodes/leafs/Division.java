package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Binary;
import org.ioopm.calculator.visitor.Visitor;

public class Division extends Binary {
    public Division(SymbolicExpression lhs, SymbolicExpression rhs) {
        super(lhs, rhs); 
    }

    public String getName() {
        return "/"; 
    }

    @Override 
    public int getPriority() {
        return 80;   
    }

    public String toString() {
        return super.toString();
    }


    public boolean equals(Object other) {
        if (other instanceof Division) {
            return equals((Division) other); 
        }
        return false;
    }

    public boolean equals(Division other) {
        return this.getLhs().equals(other.getLhs()) && this.getRhs().equals(other.getRhs());  
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
