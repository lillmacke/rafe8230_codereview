package org.ioopm.calculator.ast.nodes;

import java.util.List;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.visitor.Visitor;

public class FunctionDeclaration extends SymbolicExpression {
    private FunctionSequence sequence; 
    private FunctionCall functionCall; 

    public FunctionDeclaration(FunctionCall f, FunctionSequence s) {
        super(); 
        this.sequence = s; 
        this.functionCall = f;
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }

    public String getName(){
        return this.functionCall.getName();
    }

    public FunctionSequence getSequence() {
        return this.sequence; 
    }

    public FunctionCall getFunctionCall() {
        return this.functionCall;
    }

    public String toString() {
        String result = "function "; 
        result += this.functionCall.toString();
        result += "\n";
        result += "    " + this.sequence.toString().replace("\n", "\n    ");
        result += "\n  end";
        return result; 
    }

    public List<SymbolicExpression> getParams() {
        return this.functionCall.getArgs();
    }

    public boolean equals(Object other) {
        if (other instanceof FunctionDeclaration) {
            return equals((FunctionDeclaration) other);
        }
        return false;
    }

    public boolean equals(FunctionDeclaration other) {
        if (other == null) {
            return false;
        }
        return this.sequence.equals(other.getSequence()) && this.functionCall.equals(other.getFunctionCall());
    }

    public void addSequence(SymbolicExpression s) {
        this.sequence.add(s);
    }
}