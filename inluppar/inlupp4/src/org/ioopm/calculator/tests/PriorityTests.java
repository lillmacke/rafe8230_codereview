package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.leafs.*;

public class PriorityTests {

    private final Constant a = new Constant(1);
    private final Constant b = new Constant(2);

    private final SymbolicExpression add = new Addition(a, b);
    private final SymbolicExpression sub = new Subtraction(a, b);
    private final SymbolicExpression mul = new Multiplication(a, b);
    private final SymbolicExpression div = new Division(a, b);
    private final SymbolicExpression assign = new Assignment(a, new Variable("x"));

    // Same level
    @Test void addEqualsSub() { assertEquals(add.getPriority(), sub.getPriority()); }
    @Test void mulEqualsDiv() { assertEquals(mul.getPriority(), div.getPriority()); }

    // Order between levels
    @Test void mulAboveAdd()     { assertTrue(mul.getPriority() > add.getPriority()); }
    @Test void addAboveAssign()  { assertTrue(add.getPriority() > assign.getPriority()); }
    @Test void constAboveMul()   { assertTrue(a.getPriority() > mul.getPriority()); }
    @Test void varAboveMul()     { assertTrue(new Variable("x").getPriority() > mul.getPriority()); }
    @Test void sinAboveMul()     { assertTrue(new Sin(a).getPriority() > mul.getPriority()); }
    @Test void negationAboveMul(){ assertTrue(new Negation(a).getPriority() > mul.getPriority()); }
}
