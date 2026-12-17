package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.visitor.NamedConstantChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NamedConstantCheckerTest {

    private NamedConstantChecker checker;

    @BeforeEach
    void setUp() {
        checker = new NamedConstantChecker();
    }

    private boolean check(SymbolicExpression e) {
        return checker.check(e);
    }

    // Building blocks
    private final Constant a = new Constant(1);
    private final Constant b = new Constant(2);
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");

    // Same construction as CalculatorParser: new NamedConstant(name, value)
    private final NamedConstant pi = new NamedConstant("pi", Math.PI);
    private final NamedConstant e = new NamedConstant("e", Math.E);
    private final NamedConstant L = new NamedConstant("L", 6.022140857e23);

    // Legal expressions
    @Test void constantIsLegal()   { assertTrue(check(a)); }
    @Test void variableIsLegal()   { assertTrue(check(x)); }
    @Test void namedConstantAlone() { assertTrue(check(pi)); }

    @Test void legalAssignment() {
        // 1 = x
        assertTrue(check(new Assignment(a, x)));
    }

    @Test void namedConstantOnValueSideIsLegal() {
        // pi = x (using pi as a value is fine)
        assertTrue(check(new Assignment(pi, x)));
    }

    @Test void namedConstantInExpressionIsLegal() {
        // 2 * pi + e, no assignment at all
        assertTrue(check(new Addition(new Multiplication(b, pi), e)));
    }

    @Test void expressionWithoutAssignment() {
        // sin(1 + x) / -(2 - y)
        SymbolicExpression expr = new Division(
                new Sin(new Addition(a, x)),
                new Negation(new Subtraction(b, y)));
        assertTrue(check(expr));
    }

    @Test void chainedLegalAssignment() {
        // 2 = x = y
        assertTrue(check(new Assignment(new Assignment(b, x), y)));
    }

    // Commands
    @Test void quit()  { assertTrue(check(Quit.instance())); }
    @Test void clear() { assertTrue(check(Clear.instance())); }
    @Test void vars()  { assertTrue(check(Vars.instance())); }

    // Illegal assignments
    @Test void singleIllegal() {
        // 3.2 = pi
        assertFalse(check(new Assignment(new Constant(3.2), pi)));
    }

    @Test void illegalWithExpressionValue() {
        // (1 + x) = e
        assertFalse(check(new Assignment(new Addition(a, x), e)));
    }

    @Test void illegalAssignNamedConstantToItself() {
        // pi = pi
        assertFalse(check(new Assignment(pi, pi)));
    }

    @Test void multipleIllegal() {
        // (3.2 = pi) + (42 = L)
        assertFalse(check(new Addition(
                new Assignment(new Constant(3.2), pi),
                new Assignment(new Constant(42), L))));
    }

    @Test void illegalInsideChain() {
        // 2 = x = pi
        assertFalse(check(new Assignment(new Assignment(b, x), pi)));
    }

    @Test void illegalInsideValueOfLegal() {
        // (2 = pi) = x, the inner assignment is the illegal one
        assertFalse(check(new Assignment(new Assignment(b, pi), x)));
    }

    // Illegal nested inside every kind of node
    private SymbolicExpression bad() {
        return new Assignment(a, pi); // 1 = pi
    }

    @Test void nestedInAddLhs() { assertFalse(check(new Addition(bad(), a))); }
    @Test void nestedInAddRhs() { assertFalse(check(new Addition(a, bad()))); }
    @Test void nestedInSub()    { assertFalse(check(new Subtraction(a, bad()))); }
    @Test void nestedInMul()    { assertFalse(check(new Multiplication(bad(), a))); }
    @Test void nestedInDiv()    { assertFalse(check(new Division(a, bad()))); }
    @Test void nestedInSin()    { assertFalse(check(new Sin(bad()))); }
    @Test void nestedInCos()    { assertFalse(check(new Cos(bad()))); }
    @Test void nestedInExp()    { assertFalse(check(new Exp(bad()))); }
    @Test void nestedInLog()    { assertFalse(check(new Log(bad()))); }
    @Test void nestedInNeg()    { assertFalse(check(new Negation(bad()))); }

    @Test void deeplyNested() {
        // -(sin(2 * (1 + (1 = pi))))
        assertFalse(check(new Negation(new Sin(
                new Multiplication(b, new Addition(a, bad()))))));
    }

    // Reusing the same checker
    @Test void reusableAfterIllegal() {
        assertFalse(check(bad()));
        assertTrue(check(new Assignment(a, x)), "illegal list should be cleared between checks");
    }

    @Test void reusableAfterLegal() {
        assertTrue(check(new Assignment(a, x)));
        assertFalse(check(bad()));
    }

    // ------------------------------------------------------------------
    // The tests below need getIllegalAssignments() on NamedConstantChecker:
    //
    //     public List<Assignment> getIllegalAssignments() { return illegal; }
    //
    // If you don't add it, delete everything from here to the end of the class.
    // ------------------------------------------------------------------

    @Test void noIllegalGivesEmptyList() {
        check(new Assignment(a, x));
        assertTrue(checker.getIllegAssignments().isEmpty());
    }

    @Test void singleIllegalIsReported() {
        Assignment ass = new Assignment(new Constant(3.2), pi);
        check(ass);
        List<Assignment> illegal = checker.getIllegAssignments();
        assertEquals(1, illegal.size());
        assertSame(ass, illegal.get(0));
    }

    @Test void multipleIllegalAreAllReported() {
        // (3.2 = pi) + (42 = L) gives 2
        Assignment first = new Assignment(new Constant(3.2), pi);
        Assignment second = new Assignment(new Constant(42), L);
        check(new Addition(first, second));
        List<Assignment> illegal = checker.getIllegAssignments();
        assertEquals(2, illegal.size());
        assertTrue(illegal.contains(first));
        assertTrue(illegal.contains(second));
    }

    @Test void onlyIllegalOnesAreReported() {
        // (1 = x) + (2 = pi): only the second is illegal
        Assignment legal = new Assignment(a, x);
        Assignment illegalAss = new Assignment(b, pi);
        check(new Addition(legal, illegalAss));
        List<Assignment> illegal = checker.getIllegAssignments();
        assertEquals(1, illegal.size());
        assertSame(illegalAss, illegal.get(0));
    }

    @Test void listClearedBetweenChecks() {
        check(new Addition(new Assignment(a, pi), new Assignment(b, e)));
        assertEquals(2, checker.getIllegAssignments().size());
        check(new Assignment(a, L));
        assertEquals(1, checker.getIllegAssignments().size());
        check(a);
        assertTrue(checker.getIllegAssignments().isEmpty());
    }
}
