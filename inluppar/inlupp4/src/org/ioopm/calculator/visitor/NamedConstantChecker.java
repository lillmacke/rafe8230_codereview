package org.ioopm.calculator.visitor;

import java.util.ArrayList;
import java.util.List;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.FunctionCall;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.FunctionSequence;
import org.ioopm.calculator.ast.nodes.leafs.*;;

public class NamedConstantChecker implements Visitor {
    private final List<Assignment> illegal = new ArrayList<>(); 
    
    public boolean check(SymbolicExpression topLevel) {
        illegal.clear();
        topLevel.accept(this);
        return illegal.isEmpty(); 
    }

    public List<Assignment> getIllegAssignments() {
        return this.illegal; 
    }

    // Recurse down the AST tree
    public SymbolicExpression visit(Addition a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        return null; 
    }

    public SymbolicExpression visit(Assignment a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        if (a.getRhs().isNamedConstant()) { 
            illegal.add(a);
        }
        return null;
    }

    public SymbolicExpression visit(Scope a) {
        return a.getArg().accept(this);    
    }

    public SymbolicExpression visit(Subtraction a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        return null; 
    }

    public SymbolicExpression visit(Constant a) {
        return null; 
    }
    
    public SymbolicExpression visit(Cos a) {
        a.getArg().accept(this);
        return null; 
    }
    public SymbolicExpression visit(Division a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        return null; 
    }
    public SymbolicExpression visit(Exp a) {
        a.getArg().accept(this);
        return null;
    }

    public SymbolicExpression visit(Log a) {
        a.getArg().accept(this);
        return null;
    }

    public SymbolicExpression visit(Multiplication a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        return null;
    }


    public SymbolicExpression visit(Negation a) {
        a.getArg().accept(this);
        return null;
    }

    public SymbolicExpression visit(Sin a) {
        a.getArg().accept(this);
        return null;
    }

    public SymbolicExpression visit(Variable a) {
        return null;
    }
    public SymbolicExpression visit(Vars a) {
        return null;
    }
    public SymbolicExpression visit(Quit a) {
        return null;
    }
    public SymbolicExpression visit(Clear a) {
        return null;
    }

    @Override
    public SymbolicExpression visit(Equal n) {
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(LessEqual n) {
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(Less n) {
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(GreaterEqual n) {
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }
    @Override
    public SymbolicExpression visit(Greater n) {
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(FunctionSequence n) {
        return null;
    }

    @Override
    public SymbolicExpression visit(FunctionDeclaration n) {
        return null;
    }

    @Override
    public SymbolicExpression visit(FunctionCall n) {
        return null;
    }

    @Override
    public SymbolicExpression visit(End n) {
        return null;
    }
}