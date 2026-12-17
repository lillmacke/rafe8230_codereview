package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;

public class GetNameTests {
    private final Constant a = new Constant(1); 
    private final Constant b = new Constant(2);  
    @Test void Multiplication() { assertEquals("*", new Multiplication(a, b).getName()); }
    @Test void Addition() { assertEquals("+", new Addition(b, a).getName()); }
    @Test void Division() { assertEquals("/", new Division(b, a).getName()); }
    @Test void Subtraction() { assertEquals("-", new Subtraction(b, a).getName()); }
    @Test void Assignment() { assertEquals("=", new Assignment(b, a).getName()); }

    @Test void Negation() { assertEquals("-", new Negation(a).getName());}
    @Test void Log() { assertEquals("Log", new Log(a).getName());}
    @Test void Exp() { assertEquals("Exp", new Exp(a).getName());}
    @Test void Sin() { assertEquals("Sin", new Sin(a).getName());}
    @Test void Cos() { assertEquals("Cos", new Cos(a).getName());}
    
    @Test void Constant() { assertThrows(RuntimeException.class, () -> new Constant(2).getName()); }
    @Test void Variable() { assertEquals("x", new Variable("x").getName()); }
}

