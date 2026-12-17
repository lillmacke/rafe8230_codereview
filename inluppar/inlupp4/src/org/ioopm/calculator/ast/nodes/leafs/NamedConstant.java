package org.ioopm.calculator.ast.nodes.leafs;


public class NamedConstant extends Constant{

    private String identifier; 

    public NamedConstant(String identifier, double value) {
        super(value); 
        this.identifier = identifier; 
    }

    public boolean isNamedConstant() {
        return true; 
    }
    
    @Override 
    public String toString() {
        return this.identifier;
    }
}
