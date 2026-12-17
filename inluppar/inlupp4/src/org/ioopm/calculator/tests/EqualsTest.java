package org.ioopm.calculator.tests;
import static org.junit.jupiter.api.Assertions.*;

import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import static org.junit.Assert.assertTrue;

import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;

public class EqualsTest {
    private void checkContract(Supplier<SymbolicExpression> make) {
        SymbolicExpression a = make.get(); 
        SymbolicExpression b = make.get();
        SymbolicExpression c = make.get(); 
        // reflexive 
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a)); 

        // transitive - we have already checked that a == b
        assertTrue(b.equals(c));     
        assertTrue(a.equals(c));

        // consistency
        for(int i = 0; i < 10; i++) {
            assertTrue(a.equals(b));
        }

        // compare with null is always false 
        assertFalse(a.equals(null));
    }

    @Test void constant() {checkContract(() -> new Constant(1));}
    @Test void Variable() {checkContract(() -> new Variable("x"));}

    Constant a = new Constant(1);
    Constant b = new Constant(2);
    Variable x = new Variable("x"); 

    @Test void add() { checkContract(() -> new Addition(a, x));} 
    @Test void sub() { checkContract(() -> new Subtraction(a, x));}    
    @Test void div() { checkContract(() -> new Division(a, x));}
    @Test void mul() { checkContract(() -> new Multiplication(a, x));}
    @Test void assing() { checkContract(() -> new Assignment(a, x)); }

    @Test void neg() { checkContract(() -> new Negation(a));}
    @Test void log() { checkContract(() -> new Log(a));}
    @Test void exp() { checkContract(() -> new Exp(a));}
    @Test void cos() { checkContract(() -> new Cos(a));}
    @Test void sin() { checkContract(() -> new Sin(a));}

    @Test void quit() {checkContract(() -> Quit.instance());}
    @Test void Clear() {checkContract(() -> Clear.instance());}
    @Test void Vars() {checkContract(() -> Vars.instance());}

    @Test void CommandsNotEqual() {
        assertFalse(Quit.instance().equals(Clear.instance()));
        assertFalse(Clear.instance().equals(Vars.instance()));
    }
}
