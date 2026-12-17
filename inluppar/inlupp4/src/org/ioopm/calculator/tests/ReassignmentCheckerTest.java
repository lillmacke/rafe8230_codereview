package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.visitor.ReassignmentChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReassignmentCheckerTest {

    private ReassignmentChecker checker;

    @BeforeEach
    void setUp() {
        checker = new ReassignmentChecker();
    }

    private boolean check(SymbolicExpression e) {
        return checker.check(e);
    }

    // Building blocks
    private final Constant a = new Constant(1);
    private final Constant b = new Constant(2);
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");
    private final Variable z = new Variable("z");

    /** v = name, written the way the calculator reads it. */
    private Assignment ass(SymbolicExpression value, Variable name) {
        return new Assignment(value, name);
    }

    // ------------------------------------------------------------------
    // Positive tests: these should pass the checker
    // ------------------------------------------------------------------

    @Test void constantIsFine() { assertTrue(check(a)); }
    @Test void variableIsFine() { assertTrue(check(x)); }

    @Test void singleAssignment() {
        // 1 = x
        assertTrue(check(ass(a, x)));
    }

    @Test void differentVariables() {
        // (1 = x) + (2 = y)
        assertTrue(check(new Addition(ass(a, x), ass(b, y))));
    }

    @Test void chainedDifferentVariables() {
        // 1 = x = y = z
        assertTrue(check(ass(ass(ass(a, x), y), z)));
    }

    @Test void usingVariableIsNotAssigning() {
        // (1 = x) + x: x is read, not assigned again
        assertTrue(check(new Addition(ass(a, x), x)));
    }

    @Test void variableInValueOfItsOwnAssignment() {
        // x + 1 = x: x is assigned only once
        assertTrue(check(ass(new Addition(x, a), x)));
    }

    @Test void expressionWithoutAssignment() {
        // sin(x) * -(y / 2)
        assertTrue(check(new Multiplication(new Sin(x), new Negation(new Division(y, b)))));
    }

    @Test void namedConstantsAreIgnored() {
        // pi + (1 = x)
        assertTrue(check(new Addition(new NamedConstant("pi", Math.PI), ass(a, x))));
    }

    // Commands
    @Test void quit()  { assertTrue(check(Quit.instance())); }
    @Test void clear() { assertTrue(check(Clear.instance())); }
    @Test void vars()  { assertTrue(check(Vars.instance())); }

    // ------------------------------------------------------------------
    // Negative tests: these should fail the checker
    // ------------------------------------------------------------------

    @Test void differentValuesSameVariable() {
        // (1 = x) + (2 = x)   (from the assignment text)
        assertFalse(check(new Addition(ass(a, x), ass(b, x))));
    }

    @Test void sameValueSameVariable() {
        // (1 = x) + (1 = x)   (from the assignment text)
        assertFalse(check(new Addition(ass(a, x), ass(a, x))));
    }

    @Test void chainedSameVariable() {
        // 1 = x = x
        assertFalse(check(ass(ass(a, x), x)));
    }

    @Test void chainedWithGap() {
        // 1 = x = y = x
        assertFalse(check(ass(ass(ass(a, x), y), x)));
    }

    @Test void separateVariableObjectsSameName() {
        // Two different Variable objects that both say "x"
        assertFalse(check(new Addition(ass(a, new Variable("x")), ass(b, new Variable("x")))));
    }

    @Test void reassignedInsideValue() {
        // (1 = x) + 1 = x
        assertFalse(check(ass(new Addition(ass(a, x), a), x)));
    }

    @Test void oneBadAmongGood() {
        // ((1 = x) + (2 = y)) * (2 = x)
        assertFalse(check(new Multiplication(
                new Addition(ass(a, x), ass(b, y)),
                ass(b, x))));
    }

    @Test void threeTimes() {
        // (1 = x) + (2 = x) + (1 = x)
        assertFalse(check(new Addition(new Addition(ass(a, x), ass(b, x)), ass(a, x))));
    }

    // Reassignment spread across every kind of node
    @Test void inSubtraction()    { assertFalse(check(new Subtraction(ass(a, x), ass(b, x)))); }
    @Test void inMultiplication() { assertFalse(check(new Multiplication(ass(a, x), ass(b, x)))); }
    @Test void inDivision()       { assertFalse(check(new Division(ass(a, x), ass(b, x)))); }
    @Test void inSin()            { assertFalse(check(new Addition(new Sin(ass(a, x)), ass(b, x)))); }
    @Test void inCos()            { assertFalse(check(new Addition(new Cos(ass(a, x)), ass(b, x)))); }
    @Test void inExp()            { assertFalse(check(new Addition(new Exp(ass(a, x)), ass(b, x)))); }
    @Test void inLog()            { assertFalse(check(new Addition(new Log(ass(a, x)), ass(b, x)))); }
    @Test void inNegation()       { assertFalse(check(new Addition(new Negation(ass(a, x)), ass(b, x)))); }

    @Test void deeplyNested() {
        // -(sin(2 * (1 = x))) + log(exp(2 = x))
        assertFalse(check(new Addition(
                new Negation(new Sin(new Multiplication(b, ass(a, x)))),
                new Log(new Exp(ass(b, x))))));
    }

    // ------------------------------------------------------------------
    // Reusing the same checker: what was seen in one check must not leak
    // into the next
    // ------------------------------------------------------------------

    @Test void sameVariableInSeparateChecks() {
        // 1 = x, then 2 = x as a new input: both fine on their own
        assertTrue(check(ass(a, x)));
        assertTrue(check(ass(b, x)), "assigned variables should be cleared between checks");
    }

    @Test void reusableAfterFailure() {
        assertFalse(check(new Addition(ass(a, x), ass(b, x))));
        assertTrue(check(ass(a, x)), "state should be cleared between checks");
    }

    @Test void reusableAfterSuccess() {
        assertTrue(check(new Addition(ass(a, x), ass(b, y))));
        assertFalse(check(new Addition(ass(a, y), ass(b, y))));
    }
}
