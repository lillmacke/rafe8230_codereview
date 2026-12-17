package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Atom;
import org.ioopm.calculator.visitor.Visitor;

public class Variable extends Atom implements Comparable<Variable> {
    private String identifier;

    public Variable(String identifier) {
        this.identifier = identifier;
    }

    public String toString() {
        return this.identifier;
    }

    public String getName() {
        return this.toString(); 
    }

    @Override 
    public boolean isVariable() {
        return true; 
    }

    @Override 
    public int compareTo(Variable other) {
        return this.identifier.compareTo(other.identifier);   
    }

    public boolean equals(Object other) {
        if (other instanceof Variable) {
            return this.equals((Variable) other);
        } else {
            return false;
        }
    }

    public boolean equals(Variable other) {
        return this.identifier.equals(other.identifier);
    }

    @Override
    public int hashCode() {
        return this.identifier.hashCode();
    }
    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }

}
