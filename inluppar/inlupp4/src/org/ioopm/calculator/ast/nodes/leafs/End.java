package org.ioopm.calculator.ast.nodes.leafs;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Command;
import org.ioopm.calculator.visitor.Visitor;

public class End extends Command {
    private static final End theInstance = new End();  
    private End() {}

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }

    public static End instance() {
        return theInstance; 
    }

    @Override 
    public String toString() {
        return "end";
    }
}
