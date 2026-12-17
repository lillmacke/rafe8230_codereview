package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.ioopm.calculator.ast.*;
import org.ioopm.calculator.parser.CalculatorParser;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.visitor.EvaluationVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ScopeTests {

    private EvaluationVisitor v;
    private Environment env;
    private CalculatorParser parser;

    @BeforeEach
    void setUp() {
        v = new EvaluationVisitor();
        env = new Environment();
        parser = new CalculatorParser();
    }

    /** Parses and evaluates input in this test's environment. */
    private SymbolicExpression run(String input) throws IOException {
        return v.evaluate(parser.parse(input, env), env);
    }

    private double value(String input) throws IOException {
        return run(input).getValue();
    }

    // --- Value of a scope ---
    @Test void constantInScope()      throws IOException { assertEquals(3, value("{3}")); }
    @Test void arithmeticInScope()    throws IOException { assertEquals(7, value("{1 + 2 * 3}")); }
    @Test void scopeOverridesPrecedence() throws IOException { assertEquals(9, value("{1 + 2} * 3")); }
    @Test void nestedScopes()         throws IOException { assertEquals(5, value("{{{5}}}")); }
    @Test void scopeInFunction()      throws IOException { assertEquals(0, value("Sin({0})")); }
    @Test void negatedScope()         throws IOException { assertEquals(-4, value("-{4}")); }
    @Test void assignmentValueInScope() throws IOException { assertEquals(2, value("{2 = x}")); }

    // --- Variables assigned inside a scope are local ---
    @Test void localVariableNotVisibleAfter() throws IOException {
        run("{1 = x}");
        assertFalse(run("x").isConstant(), "x should be unbound outside the scope");
    }

    @Test void shadowingDoesNotChangeOuter() throws IOException {
        run("1 = x");
        assertEquals(2, value("{2 = x}"));
        assertEquals(1, value("x"));
    }

    @Test void localUsedLaterInSameExpression() throws IOException {
        // the local x is used inside the same scope
        assertEquals(10, value("{(5 = x) + x}"));
    }

    // --- Outer variables are visible inside a scope ---
    @Test void readOuterVariable() throws IOException {
        run("4 = y");
        assertEquals(8, value("{y * 2}"));
    }

    @Test void readOuterThroughNesting() throws IOException {
        run("3 = z");
        assertEquals(3, value("{{{z}}}"));
    }

    @Test void innerShadowsOuterInsideScope() throws IOException {
        run("1 = x");
        assertEquals(20, value("{(10 = x) + x}"));
    }

    // --- Nested scopes ---
    @Test void nestedShadowingRestoresEachLevel() throws IOException {
        run("1 = x");
        // innermost x = 3, middle x = 2, result is inner + middle
        assertEquals(5, value("{(2 = x) + {3 = x}}"));
        assertEquals(1, value("x"));
    }

    @Test void innerScopeSeesMiddleScope() throws IOException {
        assertEquals(4, value("{(2 = x) + {x}}"));
    }

    // --- Result assigned outside a scope ---
    @Test void assignScopeResultOutside() throws IOException {
        run("{5 = x} = y");
        assertEquals(5, value("y"));
        assertFalse(run("x").isConstant(), "x should not leak out of the scope");
    }

    @Test void scopeExampleFromSpec() throws IOException {
        // x = 1 outside; inside the scope x = 2; afterwards x is 1 again
        run("1 = x");
        assertEquals(3, value("{(2 = x) + 1}"));
        assertEquals(1, value("x"));
    }

    // --- Symbolic (unbound) values ---
    @Test void unboundVariableInScopeStaysSymbolic() throws IOException {
        assertFalse(run("{w + 1}").isConstant());
    }
}
