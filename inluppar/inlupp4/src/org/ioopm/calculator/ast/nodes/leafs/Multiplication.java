package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Binary;
import org.ioopm.calculator.visitor.Visitor;

public class Multiplication extends Binary{
    public Multiplication(SymbolicExpression lhs, SymbolicExpression rhs) {
        super(lhs, rhs); 
    }

    public String getName() { 
        return "*"; 
    }

    @Override
    public int getPriority() {
        return 80; 
    }

    public String toString() {
        return super.toString();
    }

    public boolean equals(Object other) {
        if (other instanceof Multiplication) {
            return equals((Multiplication) other);  
        }
        return false; 
    }

    public boolean equals(Multiplication other) {
        return this.getLhs().equals(other.getLhs()) && this.getRhs().equals(other.getRhs());  
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}

