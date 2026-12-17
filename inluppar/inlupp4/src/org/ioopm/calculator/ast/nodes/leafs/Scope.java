package org.ioopm.calculator.ast.nodes.leafs;
import java.lang.foreign.SymbolLookup;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;

public class Scope extends Unary {
    public Scope(SymbolicExpression arg) {
        super(arg);
    }    

    @Override  
    public String toString() {
        return "{ " + this.getArg() + " }"; 
    }

    public boolean equals(Object other) {
        if (other instanceof Scope) {
            return equals((Scope) other); 
        }
        return false; 
    }
    
    public boolean equals(Scope other) {
        return this.getArg().equals(other.getArg()); 
    }


    public SymbolicExpression accept(Visitor v) {
        return v.visit(this); 
    }
}
