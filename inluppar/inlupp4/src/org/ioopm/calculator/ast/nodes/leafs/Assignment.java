package org.ioopm.calculator.ast.nodes.leafs;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Binary;
import org.ioopm.calculator.visitor.Visitor;

public class Assignment extends Binary {

    public Assignment(SymbolicExpression lhs, SymbolicExpression rhs) {
        super(lhs, rhs); 
    }

    public String getName() {
        return "=";  
    }

    public int getPriority() {
        return 60; 
    }

    public String toString() {
        return super.toString(); 
    }

    public boolean equals(Object other) {
        if (other instanceof Assignment) {
            return this.equals((Assignment) other );  
        }
        return false; 
    }

    public boolean equals(Assignment other) {
        return this.getLhs().equals(other.getLhs()) && this.getRhs().equals(other.getRhs()); 
    }
        
    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
