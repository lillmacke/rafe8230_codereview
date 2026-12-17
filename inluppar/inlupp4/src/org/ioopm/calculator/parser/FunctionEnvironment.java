package org.ioopm.calculator.parser;

import java.util.HashMap;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;

public class FunctionEnvironment {
    private HashMap<String, FunctionDeclaration> map; 

    public FunctionEnvironment() {
        this.map = new HashMap<>();
    }

    public void put(String s, FunctionDeclaration f) {
        this.map.put(s, f);
    }

    public FunctionDeclaration get(String s) {
        return this.map.get(s);
    }

    public Integer size() {
        return this.map.size();
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public void clear() {
        this.map.clear();
    }
}