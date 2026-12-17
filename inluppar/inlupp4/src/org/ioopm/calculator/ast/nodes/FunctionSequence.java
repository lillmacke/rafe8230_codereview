package org.ioopm.calculator.ast.nodes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.visitor.Visitor;

public class FunctionSequence extends SymbolicExpression {
    private List<SymbolicExpression> list = new ArrayList<>(); 

    public FunctionSequence() {
        super();
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }

    public List<SymbolicExpression> getSequence() {
        return this.list; 
    }

    @Override 
    public String toString() {
        String result = ""; 
        for(SymbolicExpression s : list) {
            if (list.getLast().equals(s)) {
                result += s.toString();  
                break; 
            }
            result += s.toString() + "\n";
        }
        return result;
    }

    public void add(SymbolicExpression l) {
        this.list.add(l);
    }

    public boolean equals(Object other) {
        if (other instanceof FunctionSequence) {
            return equals((FunctionSequence) other);
        }
        return false; 
    }

    public boolean equals(FunctionSequence other) {
        if (other == null) {
            return false;
        }
        return this.list.equals(other.list);
    }
}
