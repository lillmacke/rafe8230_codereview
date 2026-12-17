package org.ioopm.calculator.ast.nodes;

import org.ioopm.calculator.ast.SymbolicExpression;

public abstract class Conditional extends SymbolicExpression {
    private SymbolicExpression conditionalRhs; 
    private SymbolicExpression conditionalLhs;  
    private SymbolicExpression scopeLhs;
    private SymbolicExpression scopeRhs; 

    public Conditional(SymbolicExpression conditionalLhs, SymbolicExpression conditionalRhs,
                        SymbolicExpression scopeLhs, SymbolicExpression scopeRhs
    ) {
        super(); 
        this.conditionalLhs = conditionalLhs;
        this.conditionalRhs = conditionalRhs;
        this.scopeLhs = scopeLhs;
        this.scopeRhs = scopeRhs;
    }

    public String toString() {
        return "if " + this.getConditionalLhs() + " " + this.getName() + " " + this.getConditionalRhs()
                + " " + this.getScopeTrue() + " else " + this.getScopeFalse(); 
    }

    public boolean isConditional() {
        return true; 
    }

    public SymbolicExpression getConditionalLhs() {
        return this.conditionalLhs; 
    }
    public SymbolicExpression getConditionalRhs() {
        return this.conditionalRhs; 
    }
    public SymbolicExpression getScopeTrue() {
        return this.scopeLhs; 
    }
    public SymbolicExpression getScopeFalse() {
        return this.scopeRhs; 
    }
}
