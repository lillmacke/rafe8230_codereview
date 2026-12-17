package org.ioopm.calculator.ast.nodes;

import java.util.ArrayList;
import java.util.List;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.visitor.Visitor;

public class FunctionCall extends SymbolicExpression {
    private String identifier;  
    private List<SymbolicExpression> list = new ArrayList<>(); 

    public FunctionCall(String identifier) {
        super();
        this.identifier = identifier;
    }

    public String getName() {
        return this.identifier;
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }

    @Override
    public int hashCode() {
        return this.identifier.hashCode(); 
    }

    public void addArg(SymbolicExpression arg) {
        this.list.add(arg); 
    }    

    public List<SymbolicExpression> getArgs() {
        return this.list;
    }

    public String toString() {
        String args = ""; 
        for (SymbolicExpression s : list) {
            if (list.getLast().equals(s)) {
                args += s.toString();  
                break;
            }
            args += s.toString() + ", ";  
        }
        return this.identifier + "(" + args + ")"; 
    }

    public boolean equals(Object other) {
        if (other instanceof FunctionCall) {
            return equals((FunctionCall) other);
        }
        return false;
    } 

    public boolean equals(FunctionCall other) {
        if (other == null) {
            return false;
        }
        return this.list.equals(other.list) && this.identifier.equals(other.identifier);
    }
}
