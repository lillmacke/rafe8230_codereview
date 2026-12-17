package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.parser.*;

public class ParserTests {
    private final CalculatorParser parser = new CalculatorParser();

    private final Constant a = new Constant(1);
    private final Constant b = new Constant(2);
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");

    // Steps 1-4: build, toString, parse, compare with equals
    private void roundTrip(SymbolicExpression e) throws IOException {
        assertEquals(e, parser.parse(e.toString(), new Environment()));
    }

    // Hand-written input, for strings toString never produces
    private void parsesTo(String input, SymbolicExpression expected) throws IOException {
        assertEquals(expected, parser.parse(input, new Environment()));
    }

    // ---- Leaves ----
    @Test void constant()         throws IOException { roundTrip(a); }
    @Test void constantDecimal()  throws IOException { roundTrip(new Constant(3.25)); }
    @Test void constantZero()     throws IOException { roundTrip(new Constant(0)); }
    @Test void constantInteger()  throws IOException { parsesTo("42", new Constant(42)); }
    @Test void variable()         throws IOException { roundTrip(x); }
    @Test void variableLong()     throws IOException { roundTrip(new Variable("abc")); }
    @Test void parenthesisedLeaf()throws IOException { parsesTo("(1)", a); }

    // ---- Unaries of leaves ----
    @Test void negation()   throws IOException { roundTrip(new Negation(b)); }
    @Test void negVariable()throws IOException { roundTrip(new Negation(x)); }
    @Test void sin()        throws IOException { roundTrip(new Sin(b)); }
    @Test void cos()        throws IOException { roundTrip(new Cos(b)); }
    @Test void exp()        throws IOException { roundTrip(new Exp(b)); }
    @Test void log()        throws IOException { roundTrip(new Log(b)); }
    @Test void sinVariable()throws IOException { roundTrip(new Sin(x)); }

    // ---- Binaries of leaves ----
    @Test void add() throws IOException { roundTrip(new Addition(a, b)); }
    @Test void sub() throws IOException { roundTrip(new Subtraction(a, b)); }
    @Test void mul() throws IOException { roundTrip(new Multiplication(b, a)); }
    @Test void div() throws IOException { roundTrip(new Division(b, a)); }
    @Test void addVariables() throws IOException { roundTrip(new Addition(x, y)); }

    // ---- Precedence: * and / bind tighter than + and - ----
    @Test void mulBeforeAdd() throws IOException {
        parsesTo("1 + 2 * x", new Addition(a, new Multiplication(b, x)));
    }
    @Test void mulBeforeAddLeft() throws IOException {
        parsesTo("2 * x + 1", new Addition(new Multiplication(b, x), a));
    }
    @Test void parensOverridePrecedence() throws IOException {
        parsesTo("(1 + 2) * x", new Multiplication(new Addition(a, b), x));
    }

    // ---- Associativity: left to right ----
    @Test void subLeftAssoc() throws IOException {
        parsesTo("1 - 2 - x", new Subtraction(new Subtraction(a, b), x));
    }
    @Test void divLeftAssoc() throws IOException {
        parsesTo("1 / 2 / x", new Division(new Division(a, b), x));
    }
    @Test void subRightNested() throws IOException {
        roundTrip(new Subtraction(a, new Subtraction(b, x)));   // 1 - (2 - x)
    }

    // ---- Nested trees (needs toString to add parens where required) ----
    @Test void exampleFromSpec() throws IOException {
        roundTrip(new Addition(new Constant(42), new Negation(new Constant(4711))));
    }
    @Test void mulOfSums() throws IOException {
        roundTrip(new Multiplication(new Addition(a, b), new Subtraction(x, a)));
    }
    @Test void unaryOfBinary() throws IOException {
        roundTrip(new Sin(new Addition(x, a)));
    }
    @Test void negOfBinary() throws IOException {
        roundTrip(new Negation(new Multiplication(a, x)));
    }
    @Test void nestedFunctions() throws IOException {
        roundTrip(new Log(new Exp(new Cos(x))));
    }

    // ---- Corner cases ----
    @Test void tripleNegation() throws IOException {
        parsesTo("- - - x", new Negation(new Negation(new Negation(x))));
    }
    @Test void extraParens() throws IOException {
        parsesTo("((1 + 2))", new Addition(a, b));
    }
    @Test void noSpaces() throws IOException {
        parsesTo("1+2*x", new Addition(a, new Multiplication(b, x)));
    }

    // ---- Assignment ----
    @Test void assignment() throws IOException { roundTrip(new Assignment(a, x)); }
    @Test void assignExpression() throws IOException {
        roundTrip(new Assignment(new Addition(a, b), x));
    }
    @Test void chainedAssignment() throws IOException {
        parsesTo("1 = x = y", new Assignment(new Assignment(a, x), y));
    }

    // ---- Scopes: { ... } ----
    // Assumes: new Scope(SymbolicExpression), toString prints "{ ... }",
    // equals compares the inner expression.

    // Simple scopes
    @Test void scopeConstant()  throws IOException { roundTrip(new Scope(a)); }
    @Test void scopeVariable()  throws IOException { roundTrip(new Scope(x)); }
    @Test void scopeOfBinary()  throws IOException { roundTrip(new Scope(new Addition(a, b))); }
    @Test void scopeHandWritten() throws IOException {
        parsesTo("{1 + 2}", new Scope(new Addition(a, b)));
    }
    @Test void scopeSpaces() throws IOException {
        parsesTo("{   x   }", new Scope(x));
    }

    // A scope is its own node, unlike parentheses
    @Test void scopeIsNotParens() throws IOException {
        assertNotEquals(parser.parse("(1)", new Environment()),
                        parser.parse("{1}", new Environment()));
    }
    @Test void parensInsideScope() throws IOException {
        parsesTo("{(1 + 2)}", new Scope(new Addition(a, b)));
    }
    @Test void scopeInsideParens() throws IOException {
        parsesTo("({1})", new Scope(a));
    }

    // Nested scopes
    @Test void nestedScopes() throws IOException { roundTrip(new Scope(new Scope(x))); }
    @Test void tripleNestedScopes() throws IOException {
        parsesTo("{{{1}}}", new Scope(new Scope(new Scope(a))));
    }
    @Test void nestedScopeInBinary() throws IOException {
        roundTrip(new Scope(new Addition(x, new Scope(new Multiplication(b, y)))));
    }

    // Assignment inside scopes
    @Test void scopeWithAssignment() throws IOException {
        roundTrip(new Scope(new Assignment(a, x)));
    }
    @Test void scopeWithChainedAssignment() throws IOException {
        parsesTo("{1 = x = y}", new Scope(new Assignment(new Assignment(a, x), y)));
    }
    @Test void scopeAssignedOutside() throws IOException {
        parsesTo("{1 = x} = y", new Assignment(new Scope(new Assignment(a, x)), y));
    }
    @Test void scopeExampleFromSpec() throws IOException {
        parsesTo("(1 = x) + {(2 = x) + x}",
                 new Addition(new Assignment(a, x),
                              new Scope(new Addition(new Assignment(b, x), x))));
    }
    @Test void nestedScopesWithAssignments() throws IOException {
        parsesTo("{(1 = x) + {2 = x}}",
                 new Scope(new Addition(new Assignment(a, x),
                                        new Scope(new Assignment(b, x)))));
    }

    // Scopes inside binary and unary operations
    @Test void scopeLeftOperand() throws IOException {
        roundTrip(new Addition(new Scope(a), b));
    }
    @Test void scopeRightOperand() throws IOException {
        roundTrip(new Multiplication(b, new Scope(new Addition(x, a))));
    }
    @Test void scopeBothOperands() throws IOException {
        roundTrip(new Subtraction(new Scope(x), new Scope(y)));
    }
    @Test void negOfScope() throws IOException {
        parsesTo("-{x}", new Negation(new Scope(x)));
    }
    @Test void sinOfScope() throws IOException { roundTrip(new Sin(new Scope(x))); }

    // Precedence: a scope groups like parentheses
    @Test void scopeOverridesPrecedence() throws IOException {
        parsesTo("{1 + 2} * x", new Multiplication(new Scope(new Addition(a, b)), x));
    }
    @Test void scopeOverridesPrecedenceRight() throws IOException {
        parsesTo("2 * {x + 1}", new Multiplication(b, new Scope(new Addition(x, a))));
    }
    @Test void precedenceInsideScope() throws IOException {
        parsesTo("{1 + 2 * x}", new Scope(new Addition(a, new Multiplication(b, x))));
    }
    @Test void scopeAsOperandOfMul() throws IOException {
        parsesTo("1 + {2} * x", new Addition(a, new Multiplication(new Scope(b), x)));
    }
    @Test void leftAssocInsideScope() throws IOException {
        parsesTo("{1 - 2 - x}", new Scope(new Subtraction(new Subtraction(a, b), x)));
    }
    @Test void scopeNoSpaces() throws IOException {
        parsesTo("{1+2}*x", new Multiplication(new Scope(new Addition(a, b)), x));
    }

    // ---- Commands ----
    @Test void quit()  throws IOException { parsesTo("Quit", Quit.instance()); }
    @Test void vars()  throws IOException { parsesTo("Vars", Vars.instance()); }
    @Test void clear() throws IOException { parsesTo("Clear", Clear.instance()); }

    // ---- Negative cases: invalid input must throw ----
    private void fails(String input) {
        assertThrows(SyntaxErrorException.class, () -> parser.parse(input, new Environment()));
    }
    @Test void danglingOperator() { fails("1 +"); }
    @Test void missingCloseParen(){ fails("(1 + 2"); }
    @Test void extraCloseParen()  { fails("1 + 2)"); }
    @Test void twoOperators()     { fails("1 * / 2"); }
    @Test void assignToConstant() { fails("1 = 2"); }
    @Test void sinWithoutArg()    { fails("Sin"); }
    @Test void emptyInput()       { fails(""); }

    // ---- Negative cases: scopes ----
    @Test void missingCloseBrace()     { fails("{1 + 2"); }
    @Test void extraCloseBrace()       { fails("1 + 2}"); }
    @Test void emptyScope()            { fails("{}"); }
    @Test void reversedBraces()        { fails("}1{"); }
    @Test void unclosedNestedScope()   { fails("{{1}"); }
    @Test void parenClosedByBrace()    { fails("(1 + 2}"); }
    @Test void braceClosedByParen()    { fails("{1 + 2)"); }
    @Test void crossedParenBrace()     { fails("({1)}"); }
    @Test void crossedBraceParen()     { fails("{(1})"); }
    @Test void danglingOperatorInScope(){ fails("{1 +}"); }
    @Test void assignToConstantInScope(){ fails("{1 = 2}"); }
    @Test void assignToScope()         { fails("1 = {x}"); }
    @Test void commandInScope()        { 
        assertThrows(IllegalArgumentException.class, () -> parser.parse("{Quit}", new Environment())); 
    }
}
