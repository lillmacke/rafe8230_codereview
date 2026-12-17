package org.ioopm.calculator.tests;
import static org.junit.jupiter.api.Assertions.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.junit.jupiter.api.Test;

public class IsConstantTests {
    
    private final Constant a = new Constant(1); 
    private final Constant b = new Constant(2);  

    @Test void Multiplication() { assertFalse(new Multiplication(a, b).isConstant()); }
    @Test void Addition() { assertFalse(new Addition(b, a).isConstant()); }
    @Test void Division() { assertFalse(new Division(b, a).isConstant()); }
    @Test void Subtraction() { assertFalse(new Subtraction(b, a).isConstant()); }
    @Test void Assignment() { assertFalse(new Assignment(b, a).isConstant()); }

    @Test void Negation() { assertFalse(new Negation(a).isConstant());}
    @Test void Log() { assertFalse( new Log(a).isConstant());}
    @Test void Exp() { assertFalse( new Exp(a).isConstant());}
    @Test void Sin() { assertFalse( new Sin(a).isConstant());}
    @Test void Cos() { assertFalse( new Cos(a).isConstant());}
    
    @Test void Constant() { assertTrue(new Constant(2).isConstant()); }
    @Test void Variable() { assertFalse(new Variable("x").isConstant()); }
}