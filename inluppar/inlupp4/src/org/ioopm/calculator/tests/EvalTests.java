package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.SyntaxErrorException;
import org.ioopm.calculator.visitor.EvaluationVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EvalTests {

    private EvaluationVisitor v;
    private Environment env;

    @BeforeEach
    void setUp() {
        v = new EvaluationVisitor();
        env = new Environment();
    }

    /** Evaluates e in this test's environment. */
    private SymbolicExpression eval(SymbolicExpression e) {
        return v.evaluate(e, env);
    }

    Constant a = new Constant(1);
    Constant b = new Constant(2);

    @Test void add() { assertEquals(2 + 1, eval(new Addition(b, a)).getValue()); }
    @Test void sub() { assertEquals(2 - 1, eval(new Subtraction(b, a)).getValue()); }
    @Test void mul() { assertEquals(2 * 1, eval(new Multiplication(b, a)).getValue()); }
    @Test void div() { assertEquals(0.5, eval(new Division(a, b)).getValue()); }

    @Test void ass() { assertEquals(2, eval(new Assignment(b, new Variable("x"))).getValue()); }

    @Test void assThrow() {
        assertThrows(IllegalExpressionException.class, () -> eval(new Assignment(a, b)));
    }

    @Test void sin() { assertEquals(Math.sin(2), eval(new Sin(b)).getValue()); }
    @Test void cos() { assertEquals(Math.cos(2), eval(new Cos(b)).getValue()); }
    @Test void exp() { assertEquals(Math.exp(2), eval(new Exp(b)).getValue()); }
    @Test void log() { assertEquals(Math.log(2), eval(new Log(b)).getValue()); }
    @Test void neg() { assertEquals(-2, eval(new Negation(b)).getValue()); }

    @Test void Quit()  { assertThrows(SyntaxErrorException.class, () -> eval(Quit.instance())); }
    @Test void Clear() { assertThrows(SyntaxErrorException.class, () -> eval(Clear.instance())); }
    @Test void Vars()  { assertThrows(SyntaxErrorException.class, () -> eval(Vars.instance())); }

    // Complex cases
    private final Variable known = new Variable("k");   // bound to 2
    private final Variable unknown = new Variable("u"); // never bound

    private void bindKnown() {
        eval(new Assignment(b, known));
    }

    @Test void addKnown() { bindKnown(); assertEquals(new Constant(3), eval(new Addition(a, known))); }
    @Test void subKnown() { bindKnown(); assertEquals(new Constant(-1), eval(new Subtraction(a, known))); }
    @Test void mulKnown() { bindKnown(); assertEquals(new Constant(2), eval(new Multiplication(a, known))); }
    @Test void divKnown() { bindKnown(); assertEquals(new Constant(0.5), eval(new Division(a, known))); }
    @Test void sinKnown() { bindKnown(); assertEquals(new Constant(Math.sin(2)), eval(new Sin(known))); }
    @Test void cosKnown() { bindKnown(); assertEquals(new Constant(Math.cos(2)), eval(new Cos(known))); }
    @Test void expKnown() { bindKnown(); assertEquals(new Constant(Math.exp(2)), eval(new Exp(known))); }
    @Test void logKnown() { bindKnown(); assertEquals(new Constant(Math.log(2)), eval(new Log(known))); }
    @Test void negKnown() { bindKnown(); assertEquals(new Constant(-2), eval(new Negation(known))); }

    @Test void assKnown() {
        bindKnown();
        Variable target = new Variable("t");
        eval(new Assignment(known, target));
        assertEquals(b, eval(target));
    }

    @Test void addUnknown() { assertEquals(new Addition(a, unknown), eval(new Addition(a, unknown))); }
    @Test void subUnknown() { assertEquals(new Subtraction(a, unknown), eval(new Subtraction(a, unknown))); }
    @Test void mulUnknown() { assertEquals(new Multiplication(a, unknown), eval(new Multiplication(a, unknown))); }
    @Test void divUnknown() { assertEquals(new Division(a, unknown), eval(new Division(a, unknown))); }
    @Test void sinUnknown() { assertEquals(new Sin(unknown), eval(new Sin(unknown))); }
    @Test void cosUnknown() { assertEquals(new Cos(unknown), eval(new Cos(unknown))); }
    @Test void expUnknown() { assertEquals(new Exp(unknown), eval(new Exp(unknown))); }
    @Test void logUnknown() { assertEquals(new Log(unknown), eval(new Log(unknown))); }
    @Test void negUnknown() { assertEquals(new Negation(unknown), eval(new Negation(unknown))); }
    @Test void varUnknown() { assertEquals(unknown, eval(unknown)); }

    @Test void mixed() {
        bindKnown();
        assertEquals(new Multiplication(new Constant(3), unknown),
                eval(new Multiplication(new Addition(known, a), unknown)));
    }

    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");

    // Arithmetic trees
    @Test void nestedArithmetic() {
        // (1 + 2) * (2 - 1) = 3
        SymbolicExpression e = new Multiplication(new Addition(a, b), new Subtraction(b, a));
        assertEquals(new Constant(3), eval(e));
    }

    @Test void deepNesting() {
        // ((1 + 2) * 2) / (2 - 1 + 2) = 2
        SymbolicExpression e = new Division(
                new Multiplication(new Addition(a, b), b),
                new Addition(new Subtraction(b, a), b));
        assertEquals(new Constant(2), eval(e));
    }

    @Test void negationOfExpression() {
        // -(1 + 2) = -3
        assertEquals(new Constant(-3), eval(new Negation(new Addition(a, b))));
    }

    // Functions of expressions
    @Test void sinOfExpression() {
        // sin(2 - 2) = 0
        assertEquals(new Constant(0), eval(new Sin(new Subtraction(b, b))));
    }

    @Test void logOfExp() {
        // log(exp(2)) = 2
        assertEquals(new Constant(2), eval(new Log(new Exp(b))));
    }

    // Variables and assignment
    @Test void assignThenUse() {
        // 2 = x, then x * x + 1 = 5
        eval(new Assignment(b, x));
        assertEquals(new Constant(5), eval(new Addition(new Multiplication(x, x), a)));
    }

    @Test void assignExpression() {
        // (1 + 2) * 2 = x gives x = 6
        eval(new Assignment(new Multiplication(new Addition(a, b), b), x));
        assertEquals(new Constant(6), eval(x));
    }

    @Test void chainedAssignment() {
        // 2 = x = y gives both 2
        eval(new Assignment(new Assignment(b, x), y));
        assertEquals(b, eval(x));
        assertEquals(b, eval(y));
    }

    @Test void reassignment() {
        // 1 = x, then x + 1 = x gives x = 2
        eval(new Assignment(a, x));
        eval(new Assignment(new Addition(x, a), x));
        assertEquals(b, eval(x));
    }

    // Bad cases inside trees
    @Test void assignToExpressionThrows() {
        // 1 = (x + 1) is not allowed
        assertThrows(IllegalExpressionException.class,
                () -> eval(new Assignment(a, new Addition(x, a))));
    }

    @Test void commandInsideTreeThrows() {
        // 1 + quit is not allowed
        assertThrows(SyntaxErrorException.class,
                () -> eval(new Addition(a, Quit.instance())));
    }
}

