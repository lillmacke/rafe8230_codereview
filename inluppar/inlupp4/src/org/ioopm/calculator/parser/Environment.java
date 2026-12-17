package org.ioopm.calculator.parser;

import java.util.HashMap;
import java.util.TreeSet;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.leafs.Variable;

public class Environment extends HashMap<Variable, SymbolicExpression>{

    @Override 
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Variables: ");
        TreeSet<Variable> vars = new TreeSet<>(this.keySet());
        for (Variable v : vars) {
            sb.append(v.toString());
            sb.append(" = ");
            sb.append(this.get(v));
            sb.append(", ");
        }
        return sb.toString();
    }
}