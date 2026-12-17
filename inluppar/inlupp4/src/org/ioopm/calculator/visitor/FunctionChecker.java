package org.ioopm.calculator.visitor;
import java.util.TreeSet;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.FunctionCall;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.FunctionSequence;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.parser.SyntaxErrorException;

public class FunctionChecker implements Visitor {
    private FunctionDeclaration func = null;
    private TreeSet<Variable> assigned = new TreeSet<>();

    public boolean check(FunctionDeclaration func) {
        this.func = func;

        for (SymbolicExpression v: func.getParams()) {
            this.assigned.add((Variable) v);
        }

        for (SymbolicExpression s : func.getSequence().getSequence()) {
            if (s.isVariable()) {
                continue;
            }
            s.accept(this);
        }
        return true;
    }

    public SymbolicExpression visit(Assignment a) {
        a.getLhs().accept(this);
        assigned.add((Variable) a.getRhs());
        return null;
    }

    public SymbolicExpression visit(Scope a) {
        a.getArg().accept(this);
        return null;
    }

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
        throw new SyntaxErrorException("Error 102: Command inside function");
    }

    public SymbolicExpression visit(Quit a) {
        throw new SyntaxErrorException("Error 102: Command inside function");
    }

    public SymbolicExpression visit(Clear a) {
        throw new SyntaxErrorException("Error 102: Command inside function");
    }

    @Override
    public SymbolicExpression visit(End n) {
        throw new SyntaxErrorException("Error 102: Command inside function");
    }

    public void checkConditionalOperand(SymbolicExpression c) {
        if (c.isVariable() && !(assigned.contains(c))) {
            throw new SyntaxErrorException("Error 328: Variable in function not defined");
        }
    }

    @Override
    public SymbolicExpression visit(Equal n) {
        checkConditionalOperand(n.getConditionalLhs());
        checkConditionalOperand(n.getConditionalRhs());
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(LessEqual n) {
        checkConditionalOperand(n.getConditionalLhs());
        checkConditionalOperand(n.getConditionalRhs());
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(Less n) {
        checkConditionalOperand(n.getConditionalLhs());
        checkConditionalOperand(n.getConditionalRhs());
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(GreaterEqual n) {
        checkConditionalOperand(n.getConditionalLhs());
        checkConditionalOperand(n.getConditionalRhs());
        n.getConditionalLhs().accept(this);
        n.getConditionalRhs().accept(this);
        n.getScopeFalse().accept(this);
        n.getScopeTrue().accept(this);
        return null;
    }

    @Override
    public SymbolicExpression visit(Greater n) {
        checkConditionalOperand(n.getConditionalLhs());
        checkConditionalOperand(n.getConditionalRhs());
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
        FunctionChecker fc = new FunctionChecker(); 
        fc.check(n);
        return null;
    }

    @Override
    public SymbolicExpression visit(FunctionCall n) {
        return null;
    }
}
