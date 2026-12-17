package org.ioopm.calculator.tests;
import static org.junit.jupiter.api.Assertions.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.junit.jupiter.api.Test;

public class IsCommandTests {
    private final Constant a = new Constant(1); 
    private final Constant b = new Constant(2);  

    @Test void quit() { assertTrue( Quit.instance().isCommand()); }

    @Test void Clear() { assertTrue( Clear.instance().isCommand()); }

    @Test void vars() { assertTrue( Vars.instance().isCommand()); }
    
    @Test void Multiplication() { assertFalse(new Multiplication(a, b).isCommand()); }
    @Test void Addition() { assertFalse(new Addition(b, a).isCommand()); }
    @Test void Division() { assertFalse(new Division(b, a).isCommand()); }
    @Test void Subtraction() { assertFalse(new Subtraction(b, a).isCommand()); }
    @Test void Assignment() { assertFalse(new Assignment(b, a).isCommand()); }

    @Test void Negation() { assertFalse(new Negation(a).isCommand());}
    @Test void Log() { assertFalse( new Log(a).isCommand());}
    @Test void Exp() { assertFalse( new Exp(a).isCommand());}
    @Test void Sin() { assertFalse( new Sin(a).isCommand());}
    @Test void Cos() { assertFalse( new Cos(a).isCommand());}
    
    @Test void Constant() { assertFalse(new Constant(2).isCommand()); }
    @Test void Variable() { assertFalse(new Variable("x").isCommand()); }
}
   