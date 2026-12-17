package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Unary;
import org.ioopm.calculator.visitor.Visitor;

public class Log extends Unary {
    public Log(SymbolicExpression arg) {
        super(arg);
    } 

    public String getName() {
        return "Log";
    }

    public String toString() {
        return super.toString();
    }

    public boolean equals(Object other) {
        if (other instanceof Log) {
            return equals((Log) other);
        }
        return false;
    }

    public boolean equals(Log other) {
        return this.getArg().equals(other.getArg()); 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
