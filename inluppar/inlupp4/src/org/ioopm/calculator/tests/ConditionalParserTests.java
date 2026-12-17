package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.Conditional;
import org.ioopm.calculator.parser.*;

/**
 * Parser tests for conditionals:  if identifier op identifier scope else scope
 *
 * Assumed API (written before Conditional exists, TDD):
 *   new Conditional(SymbolicExpression lhs, String op, SymbolicExpression rhs,
 *                   Scope ifScope, Scope elseScope)
 *   - op is one of "<", ">", "<=", ">=", "=="
 *   - toString prints e.g. "if x < y { 42 } else { 4711 }" so the parser can read it back
 *   - equals compares lhs, op, rhs, ifScope and elseScope
 *   - an if-expression is parsed where a primary is (like a scope or a parenthesis),
 *     so it can be nested and used as an operand
 *   - "if" and "else" are reserved, like Quit/Vars/Clear
 */
public class ConditionalParserTests {
    private final CalculatorParser parser = new CalculatorParser();

    private final Constant one  = new Constant(1);
    private final Constant two  = new Constant(2);
    private final Constant c42  = new Constant(42);
    private final Constant c4711 = new Constant(4711);
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");
    private final Variable z = new Variable("z");

    // Build, toString, parse, compare with equals
    private void roundTrip(SymbolicExpression e) throws IOException {
        assertEquals(e, parser.parse(e.toString(), new Environment()));
    }

    // Hand-written input
    private void parsesTo(String input, SymbolicExpression expected) throws IOException {
        assertEquals(expected, parser.parse(input, new Environment()));
    }

    // Shorthand: if lhs op rhs { thenE } else { elseE }
    private Conditional cond(SymbolicExpression lhs, String op, SymbolicExpression rhs,
                             SymbolicExpression thenE, SymbolicExpression elseE) {
        Scope t = new Scope(thenE);
        Scope f = new Scope(elseE);
        switch (op) {
            case "<":  return new Less(lhs, rhs, t, f);
            case ">":  return new Greater(lhs, rhs, t, f);
            case "<=": return new LessEqual(lhs, rhs, t, f);
            case ">=": return new GreaterEqual(lhs, rhs, t, f);
            case "==": return new Equal(lhs, rhs, t, f);
            default:   throw new IllegalArgumentException("unknown op " + op);
        }
    }

    // ---- Example from the spec ----
    @Test void exampleFromSpec() throws IOException {
        parsesTo("if x < y { 42 } else { 4711 }", cond(x, "<", y, c42, c4711));
    }
    @Test void exampleRoundTrip() throws IOException {
        roundTrip(cond(x, "<", y, c42, c4711));
    }

    // ---- Every comparison operator ----
    @Test void lessThan()       throws IOException { parsesTo("if x < y {1} else {2}",  cond(x, "<",  y, one, two)); }
    @Test void greaterThan()    throws IOException { parsesTo("if x > y {1} else {2}",  cond(x, ">",  y, one, two)); }
    @Test void lessOrEqual()    throws IOException { parsesTo("if x <= y {1} else {2}", cond(x, "<=", y, one, two)); }
    @Test void greaterOrEqual() throws IOException { parsesTo("if x >= y {1} else {2}", cond(x, ">=", y, one, two)); }
    @Test void equalTo()        throws IOException { parsesTo("if x == y {1} else {2}", cond(x, "==", y, one, two)); }

    @Test void roundTripAllOps() throws IOException {
        for (String op : new String[] { "<", ">", "<=", ">=", "==" }) {
            roundTrip(cond(x, op, y, one, two));
        }
    }

    // The operator matters for equality
    @Test void differentOpsNotEqual() throws IOException {
        assertNotEquals(parser.parse("if x < y {1} else {2}", new Environment()),
                        parser.parse("if x <= y {1} else {2}", new Environment()));
    }
    // The order of the operands matters
    @Test void swappedOperandsNotEqual() throws IOException {
        assertNotEquals(parser.parse("if x < y {1} else {2}", new Environment()),
                        parser.parse("if y < x {1} else {2}", new Environment()));
    }
    // The two branches are not interchangeable
    @Test void swappedBranchesNotEqual() throws IOException {
        assertNotEquals(parser.parse("if x < y {1} else {2}", new Environment()),
                        parser.parse("if x < y {2} else {1}", new Environment()));
    }

    // ---- Whitespace ----
    @Test void noSpaces() throws IOException {
        parsesTo("if x<y{1}else{2}", cond(x, "<", y, one, two));
    }
    @Test void noSpacesTwoCharOp() throws IOException {
        parsesTo("if x>=y{1}else{2}", cond(x, ">=", y, one, two));
    }
    @Test void extraSpaces() throws IOException {
        parsesTo("if   x   ==   y   {  1  }   else   {  2  }", cond(x, "==", y, one, two));
    }
    @Test void sameIdentifierBothSides() throws IOException {
        parsesTo("if x == x {1} else {2}", cond(x, "==", x, one, two));
    }
    @Test void longIdentifiers() throws IOException {
        parsesTo("if abc < def {1} else {2}",
                 cond(new Variable("abc"), "<", new Variable("def"), one, two));
    }

    // ---- Branch bodies are full expressions ----
    @Test void expressionsInBranches() throws IOException {
        parsesTo("if x < y { 1 + 2 * x } else { Sin(y) }",
                 cond(x, "<", y, new Addition(one, new Multiplication(two, x)), new Sin(y)));
    }
    @Test void assignmentInBranch() throws IOException {
        parsesTo("if x < y { 1 = z } else { 2 = z }",
                 cond(x, "<", y, new Assignment(one, z), new Assignment(two, z)));
    }
    @Test void scopeInsideBranch() throws IOException {
        parsesTo("if x < y { {1} } else { 2 }", cond(x, "<", y, new Scope(one), two));
    }
    @Test void branchesRoundTrip() throws IOException {
        roundTrip(cond(x, ">", y, new Subtraction(x, y), new Negation(new Addition(x, one))));
    }

    // ---- Nested ifs ----
    @Test void nestedInThenBranch() throws IOException {
        parsesTo("if x < y { if x == y {1} else {2} } else {42}",
                 cond(x, "<", y, cond(x, "==", y, one, two), c42));
    }
    @Test void nestedInElseBranch() throws IOException {
        parsesTo("if x < y {42} else { if y <= z {1} else {2} }",
                 cond(x, "<", y, c42, cond(y, "<=", z, one, two)));
    }
    @Test void nestedInBothBranches() throws IOException {
        roundTrip(cond(x, "<", y,
                       cond(x, ">", z, one, two),
                       cond(y, ">=", z, c42, c4711)));
    }
    @Test void deeplyNested() throws IOException {
        parsesTo("if x < y { if y < z { if x == z {1} else {2} } else {42} } else {4711}",
                 cond(x, "<", y, cond(y, "<", z, cond(x, "==", z, one, two), c42), c4711));
    }

    // ---- An if-expression is an expression: usable as an operand ----
    @Test void conditionalAsRightOperand() throws IOException {
        parsesTo("1 + if x < y {2} else {42}",
                 new Addition(one, cond(x, "<", y, two, c42)));
    }
    @Test void conditionalInParens() throws IOException {
        parsesTo("(if x < y {1} else {2}) * x",
                 new Multiplication(cond(x, "<", y, one, two), x));
    }
    @Test void conditionalInFunction() throws IOException {
        parsesTo("Sin(if x < y {1} else {2})", new Sin(cond(x, "<", y, one, two)));
    }
    @Test void negatedConditional() throws IOException {
        parsesTo("-(if x < y {1} else {2})", new Negation(cond(x, "<", y, one, two)));
    }
    @Test void conditionalInsideScope() throws IOException {
        parsesTo("{ if x < y {1} else {2} }", new Scope(cond(x, "<", y, one, two)));
    }
    @Test void assignConditionalResult() throws IOException {
        parsesTo("if x < y {1} else {2} = z", new Assignment(cond(x, "<", y, one, two), z));
    }
    @Test void conditionalOperandRoundTrip() throws IOException {
        roundTrip(new Addition(one, cond(x, "<", y, two, c42)));
    }

    // ---- Negative cases ----
    // Expects SyntaxErrorException or IllegalExpressionException (either is fine);
    // anything else, or no exception, fails the test.
    private void fails(String input) {
        Exception e = assertThrows(Exception.class, () -> parser.parse(input, new Environment()));
        assertTrue(e instanceof SyntaxErrorException || e instanceof IllegalExpressionException,
                   "Expected SyntaxErrorException or IllegalExpressionException for \"" + input
                   + "\" but got " + e.getClass().getSimpleName());
    }

    // "if" and "else" are keywords, not variables
    @Test void assignToIf()          { fails("1 = if"); }
    @Test void assignToElse()        { fails("1 = else"); }
    @Test void ifAsOperand()         { fails("if + 1"); }
    @Test void elseAsOperand()       { fails("else + 1"); }
    @Test void elseAlone()           { fails("else"); }
    @Test void ifAlone()             { fails("if"); }
    @Test void ifAsCondition()       { fails("if if < y {1} else {2}"); }
    @Test void elseAsCondition()     { fails("if x < else {1} else {2}"); }
    @Test void assignToIfInBranch()  { fails("if x < y {1 = if} else {2}"); }
    @Test void assignToElseInScope() { fails("{1 = else}"); }

    // Missing parts
    @Test void missingElse()         { fails("if x < y {1}"); }
    @Test void missingElseScope()    { fails("if x < y {1} else"); }
    @Test void missingThenScope()    { fails("if x < y else {2}"); }
    @Test void missingOp()           { fails("if x y {1} else {2}"); }
    @Test void missingLhs()          { fails("if < y {1} else {2}"); }
    @Test void missingRhs()          { fails("if x < {1} else {2}"); }
    @Test void missingCondition()    { fails("if {1} else {2}"); }
    @Test void elseWithoutIf()       { fails("{1} else {2}"); }

    // Braces are required around both branches
    @Test void thenWithoutBraces()   { fails("if x < y 1 else {2}"); }
    @Test void elseWithoutBraces()   { fails("if x < y {1} else 2"); }
    @Test void bothWithoutBraces()   { fails("if x < y 1 else 2"); }
    @Test void parensInsteadOfBraces(){ fails("if x < y (1) else (2)"); }
    @Test void elseIfWithoutBraces() { fails("if x < y {1} else if x > y {2} else {3}"); }
    @Test void unclosedThenScope()   { fails("if x < y {1 else {2}"); }
    @Test void unclosedElseScope()   { fails("if x < y {1} else {2"); }
    @Test void emptyThenScope()      { fails("if x < y {} else {2}"); }
    @Test void emptyElseScope()      { fails("if x < y {1} else {}"); }

    // Bad comparison operators
    @Test void singleEquals()        { fails("if x = y {1} else {2}"); }
    @Test void notEquals()           { fails("if x != y {1} else {2}"); }
    @Test void reversedLessEq()      { fails("if x =< y {1} else {2}"); }
    @Test void reversedGreaterEq()   { fails("if x => y {1} else {2}"); }
    @Test void diamondOp()           { fails("if x <> y {1} else {2}"); }
    @Test void tripleEquals()        { fails("if x === y {1} else {2}"); }
    @Test void arithmeticOp()        { fails("if x + y {1} else {2}"); }
    @Test void twoOps()              { fails("if x < > y {1} else {2}"); }

    // Leftovers and misplaced pieces
    @Test void trailingTokens()      { fails("if x < y {1} else {2} 3"); }
    @Test void doubleElse()          { fails("if x < y {1} else {2} else {3}"); }
    @Test void danglingOpInBranch()  { fails("if x < y {1 +} else {2}"); }
    @Test void commandInThenBranch() { failsAny("if x < y {Quit} else {2}"); }
    @Test void commandInElseBranch() { failsAny("if x < y {1} else {Vars}"); }

    // Commands inside scopes may be rejected with IllegalArgumentException in this
    // codebase, so these only check that some exception is thrown.
    private void failsAny(String input) {
        assertThrows(Exception.class, () -> parser.parse(input, new Environment()));
    }
}
