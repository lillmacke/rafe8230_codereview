package org.ioopm.calculator.ast.nodes.leafs;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Command;
import org.ioopm.calculator.visitor.Visitor;

public class Clear extends Command {
    private static final Clear theInstance = new Clear();  
    private Clear() { assert theInstance == null : "Clear is a singleton, use Clear.instance()"; }
    public static Clear instance() {
        return theInstance; 
    }

    @Override 
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this); 
    }
}