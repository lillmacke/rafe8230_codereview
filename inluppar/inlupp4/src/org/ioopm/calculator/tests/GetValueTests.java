package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;

public class GetValueTests {

    void constantReturnsItsValue() {
        Constant c = new Constant(42); 
        assertEquals(42.0, c.getValue());
    }

    @Test
    void negativeConstant() {
        Constant c = new Constant(-52); 
        assertEquals(c.getValue(), -52.0);
    }

    @Test 
    void variableHasNoValue() {
        Variable x = new Variable("x"); 
        assertThrows(RuntimeException.class, () -> x.getValue()); 
    }

    @Test
    void additionHasNoValue() {
        SymbolicExpression x = new Addition(new Constant(1), new Constant(10)); 
        assertThrows(RuntimeException.class, () -> x.getValue());  
    }
}
