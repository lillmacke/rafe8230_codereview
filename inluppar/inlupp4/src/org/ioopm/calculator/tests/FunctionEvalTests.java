package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.parser.CalculatorParser;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.SyntaxErrorException;
import org.ioopm.calculator.visitor.EvaluationVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Evaluation tests for function calls.
 *
 * Semantics being tested:
 *   - The body is a FunctionSequence evaluated line by line; the value of the call is the value
 *     of the LAST line. Earlier lines only matter through assignments.
 *   - Each call gets a NEW EMPTY environment holding only the parameters, bound to the
 *     VALUES of the arguments (arguments are evaluated in the caller's environment).
 *     The caller's variables are not visible inside, and assignments inside the body
 *     (and the parameters themselves) are gone after the call.
 *     DESIGN DECISION: the spec only says bodies run "inside a nested scope". We chose an
 *     empty environment instead of one stacked on the caller's, so a function's result
 *     never depends on where it is called from. Document this. These tests depend on it:
 *     callerVariablesNotVisibleInside, callerVariablesNotVisibleInsideEvenAsLastLine,
 *     innerCallDoesNotSeeOuterLocals and checkerRejectsGlobalInCondition.
 *   - Wrong argument count and calling an undefined function are errors, with the
 *     argument-count messages from the spec.
 *   - Redeclaring a name overwrites the old declaration (no overloading).
 *   - Ill-defined declarations are rejected when they are registered: a conditional on a
 *     variable that is neither a parameter nor assigned on an earlier line, or a command
 *     (Quit, Vars, Clear) in the body. A rejected declaration is not stored.
 *
 * Assumed API (adjust the helpers below if yours differs):
 *   - new FunctionCall(String name) + addArg(SymbolicExpression)
 *   - new FunctionSequence () + add(SymbolicExpression)
 *   - new FunctionDeclaration(FunctionCall header, FunctionSequence body), where the header's args
 *     are the parameter Variables
 *   - Evaluating a FunctionDeclaration with the EvaluationVisitor stores it, and the
 *     same visitor can then call it (the FunctionEnvironment lives as long as the visitor).
 *     If you store functions somewhere else, only define() needs to change.
 *   - The declaration checker runs as part of define(). If yours is a separate visitor
 *     that Calculator runs at `end`, call it at the top of define() instead.
 *   - The error for a bad call may be SyntaxErrorException or IllegalExpressionException;
 *     both are accepted.
 */
public class FunctionEvalTests {

    private EvaluationVisitor v;
    private Environment env;
    private CalculatorParser parser;

    @BeforeEach
    void setUp() {
        v = new EvaluationVisitor();
        env = new Environment();
        parser = new CalculatorParser();
    }

    // ---- Helpers ----

    /** Evaluates e in this test's (global) environment. */
    private SymbolicExpression eval(SymbolicExpression e) {
        return v.evaluate(e, env);
    }

    private double value(SymbolicExpression e) {
        return eval(e).getValue();
    }

    private FunctionCall call(String name, SymbolicExpression... args) {
        FunctionCall c = new FunctionCall(name);
        for (SymbolicExpression a : args) c.addArg(a);
        return c;
    }

    private FunctionSequence seq(SymbolicExpression... lines) {
        FunctionSequence s = new FunctionSequence();
        for (SymbolicExpression l : lines) s.add(l);
        return s;
    }

    /** Defines a function: function name(params) body... end */
    private void define(String name, Variable[] params, SymbolicExpression... body) {
        eval(new FunctionDeclaration(call(name, params), seq(body)));
    }

    private Variable[] params(Variable... ps) { return ps; }

    private void bind(double value, Variable var) {
        eval(new Assignment(new Constant(value), var));
    }

    private void assertUnbound(Variable var) {
        assertFalse(eval(var).isConstant(), var + " should be unbound in the global environment");
    }

    /** Accepts either of the calculator's error types; anything else fails. */
    private Exception evalFails(SymbolicExpression e) {
        Exception ex = assertThrows(Exception.class, () -> eval(e));
        assertTrue(ex instanceof SyntaxErrorException || ex instanceof IllegalExpressionException,
                   "Expected SyntaxErrorException or IllegalExpressionException but got "
                   + ex.getClass().getSimpleName());
        return ex;
    }

    private Constant c(double d) { return new Constant(d); }

    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");
    private final Variable z = new Variable("z");
    private final Variable a = new Variable("a");
    private final Variable b = new Variable("b");
    private final Variable n = new Variable("n");
    private final Variable m = new Variable("m");

    /** function max(x, y)  if x < y { y } else { x }  end  (the example from the spec) */
    private void defineMax() {
        define("max", params(x, y), new Less(x, y, new Scope(y), new Scope(x)));
    }

    /** function sq(x)  x * x  end */
    private void defineSq() {
        define("sq", params(x), new Multiplication(x, x));
    }

    /**
     * function f(x)
     *   x * 2 = y
     *   y + 1 = z
     *   z * z
     * end
     */
    private void defineMultiLine() {
        define("f", params(x),
               new Assignment(new Multiplication(x, c(2)), y),
               new Assignment(new Addition(y, c(1)), z),
               new Multiplication(z, z));
    }

    // ---- Basic calls ----
    @Test void maxFromSpec() {
        defineMax();
        assertEquals(7, value(call("max", c(5), c(7))));
    }
    @Test void maxOtherOrder() {
        defineMax();
        assertEquals(7, value(call("max", c(7), c(5))));
    }
    @Test void singleLineBody() {
        defineSq();
        assertEquals(9, value(call("sq", c(3))));
    }
    @Test void zeroParams() {
        define("answer", params(), c(42));
        assertEquals(42, value(call("answer")));
    }
    @Test void argumentOrderMatters() {
        // function sub(a, b)  a - b  end ; sub(10, 3) = 7, not -7
        define("sub", params(a, b), new Subtraction(a, b));
        assertEquals(7, value(call("sub", c(10), c(3))));
    }
    @Test void resultIsConstant() {
        defineSq();
        SymbolicExpression r = eval(call("sq", c(3)));
        assertTrue(r.isConstant(), "expected a constant but got " + r);
        assertEquals(c(9), r);
    }

    // ---- Sequences: the last line is the value ----
    @Test void lastLineIsTheValue() {
        // f(3): 6 = y, 7 = z, 49
        defineMultiLine();
        assertEquals(49, value(call("f", c(3))));
    }
    @Test void earlierValuesAreDiscarded() {
        // function g()  1  2  3  end  gives 3
        define("g", params(), c(1), c(2), c(3));
        assertEquals(3, value(call("g")));
    }
    @Test void deadAssignmentHasNoEffect() {
        // function h(x)  1 + 2 = a  x + 1  end ; h(5) = 6
        define("h", params(x), new Assignment(new Addition(c(1), c(2)), a), new Addition(x, c(1)));
        assertEquals(6, value(call("h", c(5))));
    }
    @Test void assignmentAsLastLineReturnsValue() {
        // function h(x)  x + 1 = y  end ; h(5) = 6
        define("h", params(x), new Assignment(new Addition(x, c(1)), y));
        assertEquals(6, value(call("h", c(5))));
    }
    @Test void laterLineSeesEarlierAssignment() {
        // function h()  5 = a  a * 2  end ; h() = 10
        define("h", params(), new Assignment(c(5), a), new Multiplication(a, c(2)));
        assertEquals(10, value(call("h")));
    }
    @Test void parameterCanBeReassignedInside() {
        // function h(x)  x + 1 = x  x * 10  end ; h(1) = 20
        define("h", params(x), new Assignment(new Addition(x, c(1)), x), new Multiplication(x, c(10)));
        assertEquals(20, value(call("h", c(1))));
    }

    // ---- Arguments ----
    @Test void variableArgument() {
        defineSq();
        bind(5, a);
        assertEquals(25, value(call("sq", a)));
    }
    @Test void mixedArguments() {
        defineMax();
        bind(10, a);
        assertEquals(10, value(call("max", a, c(3))));
    }
    @Test void sameVariableTwice() {
        define("sub", params(a, b), new Subtraction(a, b));
        bind(4, x);
        assertEquals(0, value(call("sub", x, x)));
    }
    @Test void argumentWithSameNameAsParam() {
        // the caller's x is passed into the callee's x
        defineSq();
        bind(4, x);
        assertEquals(16, value(call("sq", x)));
    }
    @Test void argumentNamesSwapped() {
        // sub(y, x) with x = 1, y = 10 must bind a = 10, b = 1 -> 9
        define("sub", params(a, b), new Subtraction(a, b));
        bind(1, x);
        bind(10, y);
        assertEquals(9, value(call("sub", y, x)));
    }
    @Test void argumentsArePassedByValue() {
        // function h(x)  99 = x  end ; h(a) does not change the caller's a
        define("h", params(x), new Assignment(c(99), x));
        bind(5, a);
        assertEquals(99, value(call("h", a)));
        assertEquals(5, value(a));
    }

    // ---- A new empty environment per call ----
    @Test void localsDoNotLeak() {
        defineMultiLine();
        eval(call("f", c(3)));
        assertUnbound(y);
        assertUnbound(z);
    }
    @Test void parametersDoNotLeak() {
        defineSq();
        eval(call("sq", c(3)));
        assertUnbound(x);
    }
    @Test void localShadowDoesNotChangeGlobal() {
        defineMultiLine();
        bind(100, y);
        assertEquals(49, value(call("f", c(3))));
        assertEquals(100, value(y));
    }
    @Test void parameterShadowDoesNotChangeGlobal() {
        defineSq();
        bind(100, x);
        assertEquals(9, value(call("sq", c(3))));
        assertEquals(100, value(x));
    }
    @Test void callerVariablesNotVisibleInside() {
        // function h(x)  x + a  end ; with a = 5 globally, a is free inside h
        define("h", params(x), new Addition(x, a));
        bind(5, a);
        SymbolicExpression r = eval(call("h", c(1)));
        assertFalse(r.isConstant(), "the global a must not be visible inside the call, got " + r);
    }
    @Test void callerVariablesNotVisibleInsideEvenAsLastLine() {
        // function h()  a  end
        define("h", params(), a);
        bind(5, a);
        assertFalse(eval(call("h")).isConstant(), "the global a must not be visible inside the call");
    }
    @Test void callsDoNotShareLocals() {
        // set() assigns y; get() reads y. y from set() must not be visible in get().
        define("set", params(), new Assignment(c(7), y));
        define("get", params(), y);
        eval(call("set"));
        assertFalse(eval(call("get")).isConstant(), "y from an earlier call must be gone");
    }
    @Test void repeatedCallsAreIndependent() {
        defineMultiLine();
        assertEquals(49, value(call("f", c(3))));
        assertEquals(25, value(call("f", c(2))));
        assertEquals(49, value(call("f", c(3))));
    }
    @Test void namedConstantWorksInside() {
        // function circ(x)  2 * pi * x  end ; named constants don't live in the environment
        define("circ", params(x), new Multiplication(new Multiplication(c(2), new NamedConstant("pi", Math.PI)), x));
        assertEquals(2 * Math.PI * 3, value(call("circ", c(3))), 1e-9);
    }
    @Test void globalEnvironmentUsableAfterCall() {
        defineSq();
        bind(2, a);
        eval(call("sq", c(3)));
        assertEquals(3, value(new Addition(a, c(1))));
    }

    // ---- Calls inside expressions ----
    @Test void callPlusOne() {
        defineMax();
        assertEquals(8, value(new Addition(call("max", c(5), c(7)), c(1))));
    }
    @Test void twoCallsMultiplied() {
        defineSq();
        assertEquals(36, value(new Multiplication(call("sq", c(2)), call("sq", c(3)))));
    }
    @Test void callInUnary() {
        define("zero", params(), c(0));
        assertEquals(0, value(new Sin(call("zero"))));
    }
    @Test void negatedCall() {
        define("answer", params(), c(42));
        assertEquals(-42, value(new Negation(call("answer"))));
    }
    @Test void assignCallResult() {
        // sq(3) = r  makes r = 9 globally
        defineSq();
        Variable r = new Variable("r");
        eval(new Assignment(call("sq", c(3)), r));
        assertEquals(9, value(r));
    }
    @Test void callInsideScope() {
        defineSq();
        assertEquals(9, value(new Scope(call("sq", c(3)))));
    }
    @Test void callInsideConditional() {
        defineSq();
        assertEquals(4, value(new Less(c(1), c(2), new Scope(call("sq", c(2))), new Scope(c(0)))));
    }

    // ---- Functions calling functions ----
    @Test void functionCallsFunction() {
        // function sumsq(a, b)  sq(a) + sq(b)  end ; sumsq(3, 4) = 25
        defineSq();
        define("sumsq", params(a, b), new Addition(call("sq", a), call("sq", b)));
        assertEquals(25, value(call("sumsq", c(3), c(4))));
    }
    @Test void innerCallDoesNotSeeOuterLocals() {
        // function inner()  y  end ; function outer()  5 = y  inner()  end
        define("inner", params(), y);
        define("outer", params(), new Assignment(c(5), y), call("inner"));
        assertFalse(eval(call("outer")).isConstant(), "inner() must not see outer()'s y");
    }
    @Test void outerLocalsSurviveInnerCall() {
        // function inner(x)  x = y  end ; function outer()  5 = y  inner(1)  y  end ; outer() = 5
        define("inner", params(x), new Assignment(x, y));
        define("outer", params(), new Assignment(c(5), y), call("inner", c(1)), y);
        assertEquals(5, value(call("outer")));
    }
    @Test void recursion() {
        // function fact(n)
        //   n - 1 = m
        //   if n <= 1 { 1 } else { n * fact(m) }
        // end
        define("fact", params(n),
               new Assignment(new Subtraction(n, c(1)), m),
               new LessEqual(n, c(1), new Scope(c(1)), new Scope(new Multiplication(n, call("fact", m)))));
        assertEquals(120, value(call("fact", c(5))));
        assertUnbound(n);
        assertUnbound(m);
    }

    // ---- Definitions ----
    @Test void bodyIsNotEvaluatedAtDefinition() {
        // nope() fails when it is called, but defining bad() must not run its body
        assertDoesNotThrow(() -> define("bad", params(), new Assignment(c(5), y), call("nope")));
        assertUnbound(y);
        evalFails(call("bad"));
    }
    @Test void functionDefinedAfterTheCallerWorks() {
        // outer() mentions inner() before inner exists; that is fine as long as it exists at call time
        define("outer", params(x), call("inner", x));
        define("inner", params(x), new Addition(x, c(1)));
        assertEquals(2, value(call("outer", c(1))));
    }
    @Test void definingDoesNotTouchVariables() {
        defineMultiLine();
        assertUnbound(x);
        assertUnbound(y);
        assertUnbound(z);
    }
    @Test void redefinitionReplaces() {
        define("f", params(x), new Addition(x, c(1)));
        define("f", params(x), new Addition(x, c(2)));
        assertEquals(3, value(call("f", c(1))));
    }
    @Test void redefinitionWithOtherArity() {
        // no overloading: the new f(x, y) replaces f(x)
        define("f", params(x), x);
        define("f", params(x, y), new Addition(x, y));
        assertEquals(3, value(call("f", c(1), c(2))));
        evalFails(call("f", c(1)));
    }
    @Test void functionsAndVariablesDoNotClash() {
        // a variable and a function may share a name
        defineSq();
        Variable sq = new Variable("sq");
        bind(100, sq);
        assertEquals(9, value(call("sq", c(3))));
        assertEquals(100, value(sq));
    }

    // ---- Errors ----
    @Test void tooFewArguments()  { defineMax(); evalFails(call("max", c(5))); }
    @Test void tooManyArguments() { defineMax(); evalFails(call("max", c(5), c(7), c(9))); }
    @Test void argumentsToZeroParamFunction() {
        define("answer", params(), c(42));
        evalFails(call("answer", c(1)));
    }
    @Test void noArgumentsToOneParamFunction() {
        defineSq();
        evalFails(call("sq"));
    }
    @Test void undefinedFunction()  { evalFails(call("nope", c(1))); }
    @Test void functionNamesAreCaseSensitive() {
        defineMax();
        evalFails(call("Max", c(5), c(7)));
    }
    @Test void errorInsideBodyPropagates() {
        define("bad", params(x), call("nope", x));
        evalFails(call("bad", c(1)));
    }
    @Test void wrongArgumentCountInInnerCall() {
        defineMax();
        define("bad", params(x), call("max", x));
        evalFails(call("bad", c(1)));
    }
    @Test void environmentUnchangedAfterBadCall() {
        defineMax();
        bind(1, a);
        evalFails(call("max", c(5)));
        evalFails(call("nope"));
        assertEquals(1, value(a));
        assertUnbound(x);
        assertUnbound(y);
    }
    @Test void environmentUnchangedAfterErrorInBody() {
        // function bad(x)  5 = y  nope()  end ; y and x must not leak even though the call throws
        define("bad", params(x), new Assignment(c(5), y), call("nope"));
        evalFails(call("bad", c(1)));
        assertUnbound(x);
        assertUnbound(y);
    }
    @Test void callsWorkAfterAnError() {
        defineSq();
        evalFails(call("sq"));
        assertEquals(9, value(call("sq", c(3))));
    }

    // The exact messages from the spec:
    //   Error, function 'max' called with too few arguments. Expected 2, got 1.
    // The "Error, " prefix is not required, in case Calculator adds it when printing.
    private void assertMessage(SymbolicExpression e, String expected) {
        String msg = evalFails(e).getMessage();
        assertTrue(msg != null && msg.endsWith(expected), "message was: " + msg);
    }
    @Test void tooFewMessage() {
        defineMax();
        assertMessage(call("max", c(5)),
                     "Error: Too many or too few arguments in call");
    }
    @Test void tooManyMessage() {
        defineMax();
        assertMessage(call("max", c(5), c(7), c(9)),
                      "Error: Too many or too few arguments in call");
    }
    @Test void zeroArgsMessage() {
        defineSq();
        assertMessage(call("sq"),
                      "Error: Too many or too few arguments in call");
    }

    // ---- Declaration checker: ill-defined functions are rejected ----
    /** Defining must fail with one of the calculator's errors, and the function must not be stored. */
    private void defineFails(String name, Variable[] ps, SymbolicExpression... body) {
        Exception ex = assertThrows(Exception.class, () -> define(name, ps, body));
        assertTrue(ex instanceof SyntaxErrorException || ex instanceof IllegalExpressionException,
                   "Expected SyntaxErrorException or IllegalExpressionException but got "
                   + ex.getClass().getSimpleName());
    }

    @Test void checkerRejectsUndefinedVariableInCondition() {
        // function bad(x)  if x < u { 1 } else { 2 }  end   (u is never defined)
        defineFails("bad", params(x), new Less(x, new Variable("u"), new Scope(c(1)), new Scope(c(2))));
        evalFails(call("bad", c(1)));   // not stored
    }
    @Test void checkerRejectsGlobalInCondition() {
        // Globals are not visible inside a function (empty environment), so a is undefined there
        bind(5, a);
        defineFails("bad", params(x), new Less(x, a, new Scope(c(1)), new Scope(c(2))));
    }
    @Test void checkerAcceptsParametersInCondition() {
        assertDoesNotThrow(this::defineMax);
    }
    @Test void checkerAcceptsVariableAssignedEarlierInBody() {
        // function h(x)  10 = lim  if x < lim { 1 } else { 2 }  end
        Variable lim = new Variable("lim");
        assertDoesNotThrow(() -> define("h", params(x), new Assignment(c(10), lim),
                                        new Less(x, lim, new Scope(c(1)), new Scope(c(2)))));
        assertEquals(1, value(call("h", c(3))));
        assertEquals(2, value(call("h", c(30))));
    }
    @Test void checkerRejectsVariableAssignedLaterInBody() {
        // lim is used in the condition before the line that assigns it
        Variable lim = new Variable("lim");
        defineFails("bad", params(x), new Less(x, lim, new Scope(c(1)), new Scope(c(2))),
                    new Assignment(c(10), lim));
    }
    @Test void checkerRejectsUndefinedVariableInNestedCondition() {
        // function bad(x)  if x < 1 { if u < 1 { 1 } else { 2 } } else { 3 }  end
        SymbolicExpression inner = new Less(new Variable("u"), c(1), new Scope(c(1)), new Scope(c(2)));
        defineFails("bad", params(x), new Less(x, c(1), new Scope(inner), new Scope(c(3))));
    }
    @Test void checkerAcceptsFreeVariableOutsideConditions() {
        // only conditions need defined variables; x + u is just symbolic
        assertDoesNotThrow(() -> define("h", params(x), new Addition(x, new Variable("u"))));
    }
    @Test void checkerRejectsQuitInBody()  { defineFails("bad", params(), Quit.instance()); }
    @Test void checkerRejectsVarsInBody()  { defineFails("bad", params(), c(1), Vars.instance()); }
    @Test void checkerRejectsClearInBody() { defineFails("bad", params(), Clear.instance(), c(1)); }
    @Test void checkerRejectsCommandInsideExpression() {
        // 1 + quit, nested inside the body
        defineFails("bad", params(), new Addition(c(1), Quit.instance()));
    }
}
