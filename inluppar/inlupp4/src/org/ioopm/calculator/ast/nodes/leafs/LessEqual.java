package org.ioopm.calculator.ast.nodes.leafs;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Conditional;
import org.ioopm.calculator.visitor.Visitor;

public class LessEqual extends Conditional {

    public LessEqual(SymbolicExpression conditionallhs, SymbolicExpression conditionalrhs,
                    SymbolicExpression scopeLhs, SymbolicExpression scopeRhs
    ) {
        super(conditionallhs, conditionalrhs, scopeLhs, scopeRhs);
    }

    public String getName() {
        return "<=";
    }

    @Override
    public SymbolicExpression accept(Visitor v) {
        return v.visit(this);
    }
    public boolean equals(Object other) {
        if (other instanceof LessEqual) {
            return equals((LessEqual) other); 
        }
        return false;
    }

    public boolean equals(LessEqual other) {
        return other.getConditionalLhs().equals(this.getConditionalLhs()) &&
                other.getConditionalRhs().equals(this.getConditionalRhs()) &&
                other.getScopeFalse().equals(this.getScopeFalse()) &&
                other.getScopeTrue().equals(this.getScopeTrue());
    }
}