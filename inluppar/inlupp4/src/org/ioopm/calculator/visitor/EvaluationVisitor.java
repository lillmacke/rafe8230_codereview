package org.ioopm.calculator.visitor;
import org.ioopm.calculator.ast.nodes.leafs.*;

import java.util.List;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Command;
import org.ioopm.calculator.ast.nodes.FunctionCall;
import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.FunctionSequence;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.FunctionEnvironment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.ScopedEnvironment;
import org.ioopm.calculator.parser.SyntaxErrorException;

public class EvaluationVisitor implements Visitor {
    private ScopedEnvironment env = null;
    private final FunctionEnvironment fEnv = new FunctionEnvironment(); 

    public SymbolicExpression evaluate(SymbolicExpression topLevel, Environment env) {
        this.env = new ScopedEnvironment(env);
        return topLevel.accept(this);
    }
    
    // This method gets called from Addition.accept(Visitor v) -- you should
    // be able to see from the eval() methods how these should behave (i.e., 
    // compare this method with your Addition::eval() and Symbolic.addition) 
    public SymbolicExpression visit(Addition n) {
        // Visit the left hand side and right hand side subexpressions
        SymbolicExpression left = n.getLhs().accept(this);
        SymbolicExpression right = n.getRhs().accept(this);

        // If subexpressions are fully evaluated, replace them in
        // the tree with a constant whose value is the sub of the
        // subexpressions, if not, simply construct a new addition
        // node from the new subexpressions
        if (left.isConstant() && right.isConstant()) {
            return new Constant(left.getValue() + right.getValue());
        } else {
            return new Addition(left, right);
        }
    }
    
    public SymbolicExpression visit(Scope a) {
        env.pushEnvironment();
        try {
            return a.getArg().accept(this); 
        } finally {
            env.popEnvironment();
        }
    }

    public SymbolicExpression visit(Subtraction n) {
        SymbolicExpression left = n.getLhs().accept(this);
        SymbolicExpression right = n.getRhs().accept(this);

        if (left.isConstant() && right.isConstant()) {
            return new Constant(left.getValue() - right.getValue());
        } else {
            return new Subtraction(left, right);
        }
    }
    
    public SymbolicExpression visit(Multiplication n) {
        SymbolicExpression left = n.getLhs().accept(this);
        SymbolicExpression right = n.getRhs().accept(this);

        if (left.isConstant() && right.isConstant()) {
            return new Constant(left.getValue() * right.getValue());
        } else {
            return new Multiplication(left, right);
        }
    }

    public SymbolicExpression visit(Division n) {
        SymbolicExpression left = n.getLhs().accept(this);
        SymbolicExpression right = n.getRhs().accept(this);

        if (left.isConstant() && right.isConstant()) {
            return new Constant(left.getValue() / right.getValue());
        } else {
            return new Division(left, right);
        }
    }


    public SymbolicExpression visit(Assignment n) {
        SymbolicExpression right = n.getRhs();

        if (!(right instanceof Variable)) {
            throw new IllegalExpressionException("Error: Cannot redefine named constant " + n.getRhs()); 
        }
        SymbolicExpression value = n.getLhs().accept(this);
        env.put((Variable) right, value);
        return value; 
    }

    public SymbolicExpression visit(Cos n) {
        SymbolicExpression arg = n.getArg().accept(this); 

        if (arg.isConstant()) {
            return new Constant(Math.cos(arg.getValue())); 
        } else {
            return new Cos(arg); 
        }
    }

    public SymbolicExpression visit(Sin n) {
        SymbolicExpression arg = n.getArg().accept(this); 

        if (arg.isConstant()) {
            return new Constant(Math.sin(arg.getValue())); 
        } else {
            return new Sin(arg); 
        }
    }

    public SymbolicExpression visit(Exp n) {
        SymbolicExpression arg = n.getArg().accept(this); 

        if (arg.isConstant()) {
            return new Constant(Math.exp(arg.getValue())); 
        } else {
            return new Exp(arg); 
        }
    }

    public SymbolicExpression visit(Log n) {
        SymbolicExpression arg = n.getArg().accept(this); 

        if (arg.isConstant()) {
            return new Constant(Math.log(arg.getValue())); 
        } else {
            return new Log(arg); 
        }
    }

    public SymbolicExpression visit(Negation n) {
        SymbolicExpression arg = n.getArg().accept(this); 

        if (arg.isConstant()) {
            return new Constant(-1 * arg.getValue()); 
        } else {
            return new Negation(arg); 
        }
    }

    public SymbolicExpression visit(Constant n) {
        return new Constant(n.getValue());     
    }

    public SymbolicExpression visit(Variable n) {
        if (env.containsKey(n)) {
            return env.get(n);
        }
        return n;
    }
    
    public SymbolicExpression visit(Command n) {
        throw new SyntaxErrorException("Commans may not be evaluated"); 
    }
    
    public SymbolicExpression visit(Quit n) {
        return visit((Command) n); 
    }
    public SymbolicExpression visit(Clear n) {
        return visit((Command) n); 
    }
    public SymbolicExpression visit(Vars n) {
        return visit((Command) n); 
    }

    public SymbolicExpression visit(End n) {
        return visit((Command) n);
    }

    @Override
    public SymbolicExpression visit(Equal n) {
        SymbolicExpression resCLhs = n.getConditionalLhs().accept(this);
        SymbolicExpression resCRhs = n.getConditionalRhs().accept(this);

        if (!resCLhs.isConstant() || !resCRhs.isConstant()) {
            throw new IllegalExpressionException("Error: Expected both comparison operators to be constants"); 
        }

        if (resCLhs.getValue() == resCRhs.getValue()) {
            return n.getScopeTrue().accept(this);
  
        }
        return n.getScopeFalse().accept(this);
    }

    @Override
    public SymbolicExpression visit(LessEqual n) {
        SymbolicExpression resCLhs = n.getConditionalLhs().accept(this);
        SymbolicExpression resCRhs = n.getConditionalRhs().accept(this);

        if (!resCLhs.isConstant() || !resCRhs.isConstant()) {
            throw new IllegalExpressionException("Error: Expected both comparison operators to be constants"); 
        }

        if (resCLhs.getValue() <= resCRhs.getValue()) {
            return n.getScopeTrue().accept(this);
  
        }
        return n.getScopeFalse().accept(this);
    }

    @Override
    public SymbolicExpression visit(Less n) {
        SymbolicExpression resCLhs = n.getConditionalLhs().accept(this);
        SymbolicExpression resCRhs = n.getConditionalRhs().accept(this);

        if (!resCLhs.isConstant() || !resCRhs.isConstant()) {
            throw new IllegalExpressionException("Error: Expected both comparison operators to be constants"); 
        }

        if (resCLhs.getValue() < resCRhs.getValue()) {
            return n.getScopeTrue().accept(this);
  
        }
        return n.getScopeFalse().accept(this);
    }

    @Override
    public SymbolicExpression visit(GreaterEqual n) {
        SymbolicExpression resCLhs = n.getConditionalLhs().accept(this);
        SymbolicExpression resCRhs = n.getConditionalRhs().accept(this);

        if (!resCLhs.isConstant() || !resCRhs.isConstant()) {
            throw new IllegalExpressionException("Error: Expected both comparison operators to be constants"); 
        }

        if (resCLhs.getValue() >= resCRhs.getValue()) {
            return n.getScopeTrue().accept(this);
  
        }
        return n.getScopeFalse().accept(this);
    }
    @Override
    public SymbolicExpression visit(Greater n) {
        SymbolicExpression resCLhs = n.getConditionalLhs().accept(this);
        SymbolicExpression resCRhs = n.getConditionalRhs().accept(this);

        if (!resCLhs.isConstant() || !resCRhs.isConstant()) {
            throw new IllegalExpressionException("Error: Expected both comparison operators to be constants"); 
        }

        if (resCLhs.getValue() > resCRhs.getValue()) {
            return n.getScopeTrue().accept(this);
  
        }
        return n.getScopeFalse().accept(this);
    }   

    @Override
    public SymbolicExpression visit(FunctionCall n) {
        FunctionDeclaration f = fEnv.get(n.getName()); 
        if (f == null) { 
            throw new IllegalExpressionException("Error: Function" + n.getName() + "udefined"); 
        }

        List<SymbolicExpression> params = f.getParams(), args = n.getArgs();
        if (params.size() != args.size()) {
            throw new IllegalExpressionException("Error: Too many or too few arguments in call"); 
        }

        Environment callEnv = new Environment();

        for (int i = 0; i < params.size(); i++) {
            SymbolicExpression caurrentArg = args.get(i);
            SymbolicExpression currentParam = params.get(i);

            if (caurrentArg.isConstant()) {
                callEnv.put((Variable) currentParam, caurrentArg);

            } else if (caurrentArg.isVariable()) {
                if (!env.containsKey(caurrentArg)) {
                    throw new IllegalArgumentException("Error: Variable" + caurrentArg.getName() + "has no value");
                }

                SymbolicExpression value = env.get((Variable) caurrentArg);
                callEnv.put((Variable) currentParam, value); 

            } else {
                throw new IllegalArgumentException(
                        "Error: " + caurrentArg.getName() + "Is not a variable with value or a constant");
            }
        }

        ScopedEnvironment saved = this.env;
        this.env = new ScopedEnvironment(callEnv); 

        try {
            return f.getSequence().accept(this); 
        } finally {
            this.env = saved; 
        }
    }

    @Override
    public SymbolicExpression visit(FunctionSequence n) {
        SymbolicExpression result = null;
        for (SymbolicExpression s: n.getSequence()) {
            result = s.accept(this);
        }
        return result;
    }

    @Override
    public SymbolicExpression visit(FunctionDeclaration n) {
        FunctionChecker fc = new FunctionChecker();        
        fc.check(n);
        fEnv.put(n.getName(), n);
        return n;
    }
}