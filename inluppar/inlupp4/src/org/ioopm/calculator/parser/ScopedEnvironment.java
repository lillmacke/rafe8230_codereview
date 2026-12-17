package org.ioopm.calculator.parser;
import java.util.ArrayDeque;
import java.util.Deque;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.leafs.Variable;

public class ScopedEnvironment extends Environment {
    private final Deque<Environment> stack = new ArrayDeque<>();   
    public ScopedEnvironment(Environment global) {
        stack.push(global);
    }   

    public void pushEnvironment() {
        stack.push(new Environment());
    }

    public void popEnvironment() {
        stack.pop(); 
    }
    
    @Override 
    public SymbolicExpression get(Object key) {
        for (Environment e : stack) {
            if (e.containsKey(key)){
                return e.get(key);  
            }
        }
        return null; 
    }

    @Override 
    public boolean containsKey(Object key) {
        return get(key) != null;  
    }

    @Override 
    public SymbolicExpression put(Variable key, SymbolicExpression value) {
        return stack.peek().put(key, value);
    }
}
