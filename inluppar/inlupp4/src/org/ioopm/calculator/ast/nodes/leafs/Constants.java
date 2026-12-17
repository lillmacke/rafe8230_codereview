package org.ioopm.calculator.ast.nodes.leafs;

import java.util.HashMap;

import org.ioopm.calculator.ast.SymbolicExpression;

public class Constants {
    public static final HashMap<String, Double> namedConstants = new HashMap<>();

    static {
        Constants.namedConstants.put("pi", Math.PI);
        Constants.namedConstants.put("e", Math.E);
        Constants.namedConstants.put("phi", 1.6180339887);
        Constants.namedConstants.put("answer", 42.0);   
        Constants.namedConstants.put("L", 6.022140857 * Math.pow(10, 23));
    }

    public boolean isNamedConstant(SymbolicExpression e) {
        return e instanceof NamedConstant;  
    }
}
