package org.ioopm.calculator.ast.nodes.leafs;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Command;
import org.ioopm.calculator.visitor.Visitor;

public class Vars extends Command {
    private static final Vars theInstance = new Vars(); 
    private Vars() {assert theInstance == null : "Vars is a singleton, use Vars.instance()"; }
    public static Vars instance() {
            return theInstance; 
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
}
