package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.nodes.leafs.*;

public class ToStringTests {
    Constant a = new Constant(1); 
    Constant b = new Constant(2); 
    Variable x = new Variable("x"); 
        // Conditionals
    Variable y = new Variable("y");
    Scope s42   = new Scope(new Constant(42));
    Scope s4711 = new Scope(new Constant(4711));

    @Test void Greater()   { assertEquals("if x > y { 42.0 } else { 4711.0 }",  new Greater(x, y, s42, s4711).toString()); }
    @Test void Less()      { assertEquals("if x < y { 42.0 } else { 4711.0 }",  new Less(x, y, s42, s4711).toString()); }
    @Test void GreaterEq() { assertEquals("if x >= y { 42.0 } else { 4711.0 }", new GreaterEqual(x, y, s42, s4711).toString()); }
    @Test void LessEq()    { assertEquals("if x <= y { 42.0 } else { 4711.0 }", new LessEqual(x, y, s42, s4711).toString()); }
    @Test void Equal()     { assertEquals("if x == y { 42.0 } else { 4711.0 }", new Equal(x, y, s42, s4711).toString()); }

    @Test void ConditionalConstants() { assertEquals("if 1.0 < 2.0 { 42.0 } else { 4711.0 }", new Less(a, b, s42, s4711).toString()); }
    @Test void ConditionalExpressionBranch() {
        assertEquals("if x < y { 1.0 + x } else { 2.0 }",
            new Less(x, y, new Scope(new Addition(a, x)), new Scope(b)).toString());
    }
    @Test void NestedConditional() {
        Less inner = new Less(x, y, new Scope(a), new Scope(b));
        assertEquals("if x > y { if x < y { 1.0 } else { 2.0 } } else { 4711.0 }",
            new Greater(x, y, new Scope(inner), s4711).toString());
    }
    @Test void ConditionalInAddition() {
        assertEquals("1.0 + if x < y { 42.0 } else { 4711.0 }",
            new Addition(a, new Less(x, y, s42, s4711)).toString());
    }
    @Test void AssignConditional() {
        assertEquals("if x < y { 42.0 } else { 4711.0 } = z",
            new Assignment(new Less(x, y, s42, s4711), new Variable("z")).toString());
    }
}
