package org.ioopm.calculator.visitor;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.sound.midi.Sequence;

import org.ioopm.calculator.ast.*;
import org.ioopm.calculator.ast.nodes.FunctionCall;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.FunctionSequence;
import org.ioopm.calculator.ast.nodes.leafs.*;


public class ReassignmentChecker implements Visitor{
    // Add all uses of variables in hashmap
    private final HashMap<Variable, Assignment> assigned = new HashMap<>(); 

    // if the variable is used multiple times, add the assignments to illegal 
    private final Set<Assignment> reassinged = new LinkedHashSet<>(); 

    public boolean check(SymbolicExpression topLevel) {
        assigned.clear();
        reassinged.clear();
        topLevel.accept(this);
        return reassinged.isEmpty(); 
    }

    public SymbolicExpression visit(Assignment a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        SymbolicExpression rhs = a.getRhs();
        if (!rhs.isVariable()) {
            return null;
        }

        if (!assigned.containsKey((Variable) rhs)) {
            assigned.put((Variable) rhs, a); 
        } else {
            reassinged.add(a);
            reassinged.add(assigned.get(rhs));
        }
        return null;
    }

    public Set<Assignment> getReassignments() {
        return this.reassinged; 
    }

    public SymbolicExpression visit(Scope a) {
        a.getArg().accept(this);
        return null;    
    }

    // Recurse down the AST tree
    public SymbolicExpression visit(Addition a) {
        a.getLhs().accept(this);
        a.getRhs().accept(this);
        return null; 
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
