package org.ioopm.calculator.visitor;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.FunctionCall;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.FunctionSequence;
import org.ioopm.calculator.ast.nodes.leafs.*;

public interface Visitor {
    public SymbolicExpression visit(Addition n);
    public SymbolicExpression visit(Assignment n);
    public SymbolicExpression visit(Clear n);
    public SymbolicExpression visit(Constant n);
    public SymbolicExpression visit(Cos n);
    public SymbolicExpression visit(Division n);
    public SymbolicExpression visit(Exp n);
    public SymbolicExpression visit(Log n);
    public SymbolicExpression visit(Multiplication n);
    public SymbolicExpression visit(Negation n);
    public SymbolicExpression visit(Quit n);
    public SymbolicExpression visit(Sin n);
    public SymbolicExpression visit(Subtraction n);
    public SymbolicExpression visit(Variable n);
    public SymbolicExpression visit(Vars n);
    public SymbolicExpression visit(Scope n); 

    public SymbolicExpression visit(Greater n); 
    public SymbolicExpression visit(GreaterEqual n); 
    public SymbolicExpression visit(Less n); 
    public SymbolicExpression visit(LessEqual n); 
    public SymbolicExpression visit(Equal n); 

    public SymbolicExpression visit(FunctionCall n); 
    public SymbolicExpression visit(FunctionDeclaration n); 
    public SymbolicExpression visit(FunctionSequence n); 

    public SymbolicExpression visit(End n);
}