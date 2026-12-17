package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.parser.CalculatorParser;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.SyntaxErrorException;
import org.ioopm.calculator.visitor.EvaluationVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Evaluation tests for conditionals:  if lhs op rhs { ... } else { ... }
 *
 * Assumed API:
 *   - Less, Greater, LessEqual, GreaterEqual, Equal all extend Conditional and are built as
 *       new Less(SymbolicExpression lhs, SymbolicExpression rhs,
 *                SymbolicExpression scopeTrue, SymbolicExpression scopeFalse)
 *     with the two branches passed as Scope objects.
 *   - EvaluationVisitor evaluates lhs and rhs, throws if either is not a constant,
 *     and then evaluates ONLY the chosen branch (through visit(Scope), so variables
 *     assigned inside a branch are local to it).
 *   - The error for a non-constant condition may be SyntaxErrorException or
 *     IllegalExpressionException; both are accepted here.
 *
 * The last section parses strings first, so it also needs the parser to support if/else.
 */
public class ConditionalEvalTests {

    private EvaluationVisitor v;
    private Environment env;
    private CalculatorParser parser;

    @BeforeEach
    void setUp() {
        v = new EvaluationVisitor();
        env = new Environment();
        parser = new CalculatorParser();
    }

    /** Evaluates e in this test's environment. */
    private SymbolicExpression eval(SymbolicExpression e) {
        return v.evaluate(e, env);
    }

    private double value(SymbolicExpression e) {
        return eval(e).getValue();
    }

    private final Constant one   = new Constant(1);
    private final Constant two   = new Constant(2);
    private final Constant three = new Constant(3);
    private final Constant c42   = new Constant(42);
    private final Constant c4711 = new Constant(4711);

    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");
    private final Variable z = new Variable("z");
    private final Variable unknown = new Variable("u"); // never bound

    // Shorthands: if lhs op rhs { 42 } else { 4711 } (or custom branches)
    private Less less(SymbolicExpression l, SymbolicExpression r, SymbolicExpression t, SymbolicExpression f) {
        return new Less(l, r, new Scope(t), new Scope(f));
    }
    private Greater greater(SymbolicExpression l, SymbolicExpression r, SymbolicExpression t, SymbolicExpression f) {
        return new Greater(l, r, new Scope(t), new Scope(f));
    }
    private LessEqual lessEq(SymbolicExpression l, SymbolicExpression r, SymbolicExpression t, SymbolicExpression f) {
        return new LessEqual(l, r, new Scope(t), new Scope(f));
    }
    private GreaterEqual greaterEq(SymbolicExpression l, SymbolicExpression r, SymbolicExpression t, SymbolicExpression f) {
        return new GreaterEqual(l, r, new Scope(t), new Scope(f));
    }
    private Equal equal(SymbolicExpression l, SymbolicExpression r, SymbolicExpression t, SymbolicExpression f) {
        return new Equal(l, r, new Scope(t), new Scope(f));
    }

    private void bind(double value, Variable var) {
        eval(new Assignment(new Constant(value), var));
    }

    /** Accepts either of the calculator's error types; anything else fails. */
    private void evalFails(SymbolicExpression e) {
        Exception ex = assertThrows(Exception.class, () -> eval(e));
        assertTrue(ex instanceof SyntaxErrorException || ex instanceof IllegalExpressionException,
                   "Expected SyntaxErrorException or IllegalExpressionException but got "
                   + ex.getClass().getSimpleName());
    }

    // ---- Each operator, true and false ----
    // Using 1 and 2 (not equal values) also catches rhs accidentally being set to lhs.
    @Test void lessTrue()       { assertEquals(42,   value(less(one, two, c42, c4711))); }
    @Test void lessFalse()      { assertEquals(4711, value(less(two, one, c42, c4711))); }
    @Test void greaterTrue()    { assertEquals(42,   value(greater(two, one, c42, c4711))); }
    @Test void greaterFalse()   { assertEquals(4711, value(greater(one, two, c42, c4711))); }
    @Test void lessEqTrue()     { assertEquals(42,   value(lessEq(one, two, c42, c4711))); }
    @Test void lessEqFalse()    { assertEquals(4711, value(lessEq(two, one, c42, c4711))); }
    @Test void greaterEqTrue()  { assertEquals(42,   value(greaterEq(two, one, c42, c4711))); }
    @Test void greaterEqFalse() { assertEquals(4711, value(greaterEq(one, two, c42, c4711))); }
    @Test void equalTrue()      { assertEquals(42,   value(equal(two, two, c42, c4711))); }
    @Test void equalFalse()     { assertEquals(4711, value(equal(one, two, c42, c4711))); }
    @Test void equalFalseOtherOrder() { assertEquals(4711, value(equal(two, one, c42, c4711))); }

    // ---- Boundaries: equal operands ----
    @Test void lessWhenEqualIsFalse()      { assertEquals(4711, value(less(two, two, c42, c4711))); }
    @Test void greaterWhenEqualIsFalse()   { assertEquals(4711, value(greater(two, two, c42, c4711))); }
    @Test void lessEqWhenEqualIsTrue()     { assertEquals(42,   value(lessEq(two, two, c42, c4711))); }
    @Test void greaterEqWhenEqualIsTrue()  { assertEquals(42,   value(greaterEq(two, two, c42, c4711))); }

    // ---- Negative numbers and fractions ----
    @Test void negativeOperands() {
        assertEquals(42, value(less(new Constant(-5), new Constant(-1), c42, c4711)));
    }
    @Test void fractionalOperands() {
        assertEquals(42, value(greater(new Constant(0.75), new Constant(0.5), c42, c4711)));
    }

    // ---- The result is the evaluated branch, not a Scope ----
    @Test void resultIsConstant() {
        SymbolicExpression r = eval(less(one, two, c42, c4711));
        assertTrue(r.isConstant(), "expected a constant but got " + r);
        assertFalse(r instanceof Scope, "the branch Scope itself was returned");
        assertEquals(c42, r);
    }
    @Test void branchIsEvaluated() {
        // if 1 < 2 { 1 + 2 * 3 } else { 0 } = 7
        assertEquals(7, value(less(one, two,
                new Addition(one, new Multiplication(two, three)), new Constant(0))));
    }
    @Test void elseBranchIsEvaluated() {
        // if 2 < 1 { 0 } else { Sin(0) } = 0
        assertEquals(new Constant(0), eval(less(two, one, new Constant(0), new Sin(new Constant(0)))));
    }
    @Test void branchWithFreeVariableStaysSymbolic() {
        // A free variable in the chosen branch is fine; the result is just symbolic.
        assertEquals(new Addition(one, unknown), eval(less(one, two, new Addition(one, unknown), c4711)));
    }

    // ---- Variables in the condition ----
    @Test void variablesFromEnvironment() {
        bind(1, x);
        bind(2, y);
        assertEquals(42,   value(less(x, y, c42, c4711)));
        assertEquals(4711, value(less(y, x, c42, c4711)));
    }
    @Test void sameVariableBothSides() {
        bind(3, x);
        assertEquals(42,   value(equal(x, x, c42, c4711)));
        assertEquals(4711, value(less(x, x, c42, c4711)));
    }
    @Test void variableAgainstConstant() {
        bind(5, x);
        assertEquals(42, value(greaterEq(x, new Constant(5), c42, c4711)));
    }
    @Test void conditionSeesReassignment() {
        bind(1, x);
        bind(2, y);
        assertEquals(42, value(less(x, y, c42, c4711)));
        bind(3, x);
        assertEquals(4711, value(less(x, y, c42, c4711)));
    }
    @Test void expressionOperands() {
        // Only identifiers are allowed by the grammar, but the AST takes any expression:
        // if (1 + 2) == 3 { 42 } else { 4711 }
        assertEquals(42, value(equal(new Addition(one, two), three, c42, c4711)));
    }

    // ---- Free variables in the condition are an error ----
    @Test void freeLhsThrows()  { bind(1, y); evalFails(less(unknown, y, c42, c4711)); }
    @Test void freeRhsThrows()  { bind(1, x); evalFails(less(x, unknown, c42, c4711)); }
    @Test void bothFreeThrows() { evalFails(equal(x, y, c42, c4711)); }
    @Test void freeThrowsForEveryOperator() {
        evalFails(greater(x, y, c42, c4711));
        evalFails(lessEq(x, y, c42, c4711));
        evalFails(greaterEq(x, y, c42, c4711));
    }
    @Test void environmentUnchangedAfterError() {
        bind(1, x);
        evalFails(less(x, unknown, new Assignment(c42, z), c4711));
        assertEquals(1, value(x));
        assertFalse(eval(z).isConstant(), "z should still be unbound");
    }

    // ---- Only the chosen branch is evaluated ----
    // The untaken branch holds something that throws if it is evaluated.
    @Test void untakenElseNotEvaluated() {
        // 1 = 2 (assign to a constant) throws when evaluated
        assertEquals(42, value(less(one, two, c42, new Assignment(one, two))));
    }
    @Test void untakenThenNotEvaluated() {
        assertEquals(4711, value(less(two, one, new Assignment(one, two), c4711)));
    }
    @Test void untakenBranchWithBadConditionNotEvaluated() {
        // the else branch is an if with a free variable in its condition, which would throw
        assertEquals(42, value(less(one, two, c42, less(unknown, one, one, two))));
    }
    @Test void takenBranchErrorPropagates() {
        assertThrows(IllegalExpressionException.class,
                () -> eval(less(one, two, new Assignment(one, two), c4711)));
    }

    // ---- Assignments inside a branch are scoped ----
    @Test void assignmentValueIsReturned() {
        // if 1 < 2 { 5 = x } else { 0 } = 5
        assertEquals(5, value(less(one, two, new Assignment(new Constant(5), x), new Constant(0))));
    }
    @Test void assignmentInBranchIsLocal() {
        eval(less(one, two, new Assignment(new Constant(5), x), new Constant(0)));
        assertFalse(eval(x).isConstant(), "x should be unbound outside the branch");
    }
    @Test void assignmentInElseIsLocal() {
        eval(less(two, one, new Constant(0), new Assignment(new Constant(5), x)));
        assertFalse(eval(x).isConstant(), "x should be unbound outside the branch");
    }
    @Test void branchShadowingDoesNotChangeOuter() {
        bind(1, x);
        assertEquals(9, value(less(one, two, new Assignment(new Constant(9), x), new Constant(0))));
        assertEquals(1, value(x));
    }
    @Test void branchReadsOuterVariable() {
        bind(10, x);
        // if 1 < 2 { x + 1 } else { 0 } = 11
        assertEquals(11, value(less(one, two, new Addition(x, one), new Constant(0))));
    }
    @Test void localUsedInSameBranch() {
        // if 1 < 2 { (5 = y) + y } else { 0 } = 10
        assertEquals(10, value(less(one, two,
                new Addition(new Assignment(new Constant(5), y), y), new Constant(0))));
    }
    @Test void environmentRestoredForNextEvaluation() {
        bind(1, x);
        eval(less(one, two, new Assignment(new Constant(9), x), new Constant(0)));
        // the condition of the next if must see the outer x = 1 again
        assertEquals(42, value(less(x, two, c42, c4711)));
    }

    // ---- Nested ifs ----
    @Test void nestedInThen() {
        // if 1 < 2 { if 2 == 2 { 1 } else { 2 } } else { 42 } = 1
        assertEquals(1, value(less(one, two, equal(two, two, one, two), c42)));
    }
    @Test void nestedInElse() {
        // if 2 < 1 { 42 } else { if 1 >= 2 { 1 } else { 2 } } = 2
        assertEquals(2, value(less(two, one, c42, greaterEq(one, two, one, two))));
    }
    @Test void deeplyNested() {
        bind(1, x);
        bind(2, y);
        bind(3, z);
        // if x < y { if y < z { if x == z {1} else {2} } else {42} } else {4711} = 2
        assertEquals(2, value(less(x, y, less(y, z, equal(x, z, one, two), c42), c4711)));
    }
    @Test void innerConditionSeesOuterBranchLocal() {
        // if 1 < 2 { (5 = x) + if x > 4 {1} else {0} } else {0} = 6
        SymbolicExpression inner = greater(x, new Constant(4), one, new Constant(0));
        assertEquals(6, value(less(one, two,
                new Addition(new Assignment(new Constant(5), x), inner), new Constant(0))));
        assertFalse(eval(x).isConstant(), "x should be unbound afterwards");
    }

    // ---- An if is an expression: usable as an operand ----
    @Test void conditionalPlusOne() {
        // (if 1 < 2 {2} else {42}) + 1 = 3
        assertEquals(3, value(new Addition(less(one, two, two, c42), one)));
    }
    @Test void oneTimesConditional() {
        // 3 * if 2 < 1 {2} else {42} = 126
        assertEquals(126, value(new Multiplication(three, less(two, one, two, c42))));
    }
    @Test void twoConditionalsAdded() {
        assertEquals(42 + 4711, value(new Addition(less(one, two, c42, one), less(two, one, one, c4711))));
    }
    @Test void conditionalInFunction() {
        // Sin(if 1 < 2 {0} else {1}) = 0
        assertEquals(0, value(new Sin(less(one, two, new Constant(0), one))));
    }
    @Test void negatedConditional() {
        assertEquals(-42, value(new Negation(less(one, two, c42, c4711))));
    }
    @Test void conditionalInsideScope() {
        assertEquals(42, value(new Scope(less(one, two, c42, c4711))));
    }
    @Test void assignConditionalResult() {
        // if 1 < 2 {42} else {4711} = z, then z is 42 outside
        eval(new Assignment(less(one, two, c42, c4711), z));
        assertEquals(42, value(z));
    }

    // ---- End to end: parse, then evaluate (needs if/else in the parser) ----
    private double run(String input) throws IOException {
        return v.evaluate(parser.parse(input, env), env).getValue();
    }

    @Test void parsedExampleFromSpec() throws IOException {
        run("1 = x");
        run("2 = y");
        assertEquals(42, run("if x < y { 42 } else { 4711 }"));
        assertEquals(4711, run("if y < x { 42 } else { 4711 }"));
    }
    @Test void parsedAllOperators() throws IOException {
        run("2 = x");
        run("2 = y");
        assertEquals(2, run("if x < y {1} else {2}"));
        assertEquals(2, run("if x > y {1} else {2}"));
        assertEquals(1, run("if x <= y {1} else {2}"));
        assertEquals(1, run("if x >= y {1} else {2}"));
        assertEquals(1, run("if x == y {1} else {2}"));
    }
    @Test void parsedAsOperand() throws IOException {
        run("1 = x");
        run("2 = y");
        assertEquals(3, run("1 + if x < y {2} else {42}"));
    }
    @Test void parsedBranchAssignmentIsLocal() throws IOException {
        run("1 = x");
        run("2 = y");
        run("if x < y { 5 = z } else { 6 = z }");
        assertFalse(v.evaluate(parser.parse("z", env), env).isConstant(), "z should be unbound");
    }
    @Test void parsedFreeVariableThrows() {
        Exception ex = assertThrows(Exception.class, () -> run("if a < b {1} else {2}"));
        assertTrue(ex instanceof SyntaxErrorException || ex instanceof IllegalExpressionException,
                   "got " + ex.getClass().getSimpleName());
    }
}
