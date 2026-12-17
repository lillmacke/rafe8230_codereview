package org.ioopm.calculator.ast.nodes.leafs;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Command;
import org.ioopm.calculator.visitor.Visitor;

public class Quit extends Command {
    private static final Quit theInstance = new Quit();  
    private Quit() { assert theInstance == null : "Quit is a singleton, use Quit.instance()"; }
    public static Quit instance() {
        return theInstance; 
    }
    @Override 
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this); 
    }
}
