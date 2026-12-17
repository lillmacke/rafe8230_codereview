package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.parser.CalculatorParser;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.SyntaxErrorException;
import org.junit.jupiter.api.Test;

/**
 * Parser tests for function declarations and function calls.
 *
 * What is parsed:
 *   - Declaration header: "function f(a, b)" -> FunctionDeclaration whose header is
 *     FunctionCall "f" with the parameter Variables as args. The body is NOT parsed here:
 *     Calculator.main reads the body lines until "end" and fills the FunctionSequence, so the
 *     parser returns the declaration with an EMPTY body.
 *   - Call: an identifier directly followed by '(' is a FunctionCall, not a Variable.
 *     "f()", "f(2)", "f(x, 2)". A call is a primary, so it can be an operand anywhere
 *     ("1 + f(2)", "-f(2)", "{f(2)}") and the left side of an assignment ("f(2) = y").
 *   - Arguments can only be numbers or identifiers (spec; decided 2026-12-04), so
 *     "f(1 + 2)" and "f(g(2))" are syntax errors.
 *
 * Assumed API (adjust the helpers call/header if yours differs):
 *   - new FunctionCall(String name) + addArg(SymbolicExpression)
 *   - new FunctionSequence() (empty body) and new FunctionDeclaration(FunctionCall, FunctionSequence)
 *   - equals on FunctionCall/FunctionDeclaration is structural (see FunctionEqualsTests)
 *   - Errors are SyntaxErrorException or IllegalExpressionException; both are accepted.
 *
 * Bug these catch: before the fix, "f(2)" fails with "Unexpected '2.0'" because
 * primary() turns f into a Variable and term() then reads '(' as the next token and
 * pushes it back, so statement() sees the leftover "2)". See the callOneNumber tests.
 */
public class FunctionParserTests {

    private final CalculatorParser parser = new CalculatorParser();

    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");
    private final Variable a = new Variable("a");
    private final Variable b = new Variable("b");

    // ---- Helpers ----

    private static Constant c(double d) { return new Constant(d); }

    private static FunctionCall call(String name, SymbolicExpression... args) {
        FunctionCall fc = new FunctionCall(name);
        for (SymbolicExpression arg : args) fc.addArg(arg);
        return fc;
    }

    /** What the parser should return for the header line "function name(params)". */
    private static FunctionDeclaration header(String name, Variable... params) {
        return new FunctionDeclaration(call(name, params), new FunctionSequence());
    }

    private SymbolicExpression parse(String input) throws IOException {
        return parser.parse(input, new Environment());
    }

    private void parsesTo(String input, SymbolicExpression expected) throws IOException {
        assertEquals(expected, parse(input), "parsing \"" + input + "\"");
    }

    private void fails(String input) {
        Exception ex = assertThrows(Exception.class, () -> parse(input),
                                    "\"" + input + "\" should be rejected");
        assertTrue(ex instanceof SyntaxErrorException || ex instanceof IllegalExpressionException,
                   "\"" + input + "\": expected SyntaxErrorException or IllegalExpressionException but got "
                   + ex.getClass().getSimpleName() + ": " + ex.getMessage());
    }

    // =====================================================================
    // Declarations (header line only)
    // =====================================================================

    @Test void declarationTwoParams() throws IOException {
        parsesTo("function f(a, b)", header("f", a, b));
    }
    @Test void declarationOneParam() throws IOException {
        parsesTo("function f(x)", header("f", x));
    }
    @Test void declarationNoParams() throws IOException {
        parsesTo("function f()", header("f"));
    }
    @Test void declarationLongName() throws IOException {
        parsesTo("function max(x, y)", header("max", x, y));
    }
    @Test void declarationNoSpaces() throws IOException {
        parsesTo("function f(a,b)", header("f", a, b));
    }
    @Test void declarationExtraSpaces() throws IOException {
        parsesTo("function   f (  a ,  b  )", header("f", a, b));
    }
    @Test void declarationIsADeclaration() throws IOException {
        assertTrue(parse("function f(x)") instanceof FunctionDeclaration);
    }
    @Test void declarationParamOrderMatters() throws IOException {
        assertNotEquals(header("f", a, b), parse("function f(b, a)"));
    }
    @Test void declarationNameMatters() throws IOException {
        assertNotEquals(header("f", x), parse("function g(x)"));
    }

    // ---- Bad declarations ----
    @Test void functionWithoutName()          { fails("function"); }
    @Test void functionWithoutNameWithParams(){ fails("function (x)"); }
    @Test void functionWithoutParens()        { fails("function f"); }
    @Test void functionMissingCloseParen()    { fails("function f(x"); }
    @Test void functionMissingCloseParen2()   { fails("function f(x, y"); }
    @Test void functionOnlyOpenParen()        { fails("function f("); }
    @Test void functionTrailingComma()        { fails("function f(x,)"); }
    @Test void functionLeadingComma()         { fails("function f(, x)"); }
    @Test void functionMissingComma()         { fails("function f(x y)"); }
    @Test void functionNumberParam()          { fails("function f(1)"); }
    @Test void functionExpressionParam()      { fails("function f(x + 1)"); }
    @Test void functionNumberAsName()         { fails("function 1(x)"); }
    @Test void functionTrailingTokens()       { fails("function f(x) x + 1"); }
    @Test void functionAssignedTo()           { fails("function f(x) = y"); }
    @Test void functionInsideExpression()     { fails("1 + function f(x)"); }
    @Test void functionInsideScope()          { fails("{function f(x)}"); }
    @Test void functionCommandName()          { fails("function Quit(x)"); }

    // =====================================================================
    // Calls
    // =====================================================================

    // The reported bug: "f(2)" -> "Unexpected '2.0'"
    @Test void callOneNumber() throws IOException {
        parsesTo("f(2)", call("f", c(2)));
    }
    @Test void callOneNumberIsACall() throws IOException {
        SymbolicExpression e = parse("f(2)");
        assertTrue(e instanceof FunctionCall,
                   "f(2) should be a FunctionCall, got " + e.getClass().getSimpleName());
    }
    @Test void callNoArgs() throws IOException {
        parsesTo("f()", call("f"));
    }
    @Test void callOneVariable() throws IOException {
        parsesTo("f(x)", call("f", x));
    }
    @Test void callTwoArgs() throws IOException {
        parsesTo("f(2, x)", call("f", c(2), x));
    }
    @Test void callThreeArgs() throws IOException {
        parsesTo("f(1, x, 3)", call("f", c(1), x, c(3)));
    }
    @Test void callDecimalArg() throws IOException {
        parsesTo("f(3.25)", call("f", c(3.25)));
    }
    @Test void callNoSpaces() throws IOException {
        parsesTo("f(1,x)", call("f", c(1), x));
    }
    @Test void callExtraSpaces() throws IOException {
        parsesTo("f (  1 ,  x  )", call("f", c(1), x));
    }
    @Test void callLongName() throws IOException {
        parsesTo("max(5, 7)", call("max", c(5), c(7)));
    }
    @Test void callArgOrderMatters() throws IOException {
        assertNotEquals(call("f", c(1), c(2)), parse("f(2, 1)"));
    }

    // A plain identifier is still a Variable, not a call with no args
    @Test void variableStillVariable() throws IOException {
        parsesTo("f", new Variable("f"));
    }
    @Test void variableNotCall() throws IOException {
        assertFalse(parse("f") instanceof FunctionCall);
    }

    // Built-in unary functions keep their meaning
    @Test void sinStillSin() throws IOException {
        parsesTo("Sin(2)", new Sin(c(2)));
    }
    @Test void sinOfCall() throws IOException {
        parsesTo("Sin(f(2))", new Sin(call("f", c(2))));
    }
    @Test void negStillNeg() throws IOException {
        parsesTo("Neg(x)", new Negation(x));
    }

    // ---- Calls inside expressions ----
    @Test void callRightOfAdd() throws IOException {
        parsesTo("1 + f(2)", new Addition(c(1), call("f", c(2))));
    }
    @Test void callLeftOfAdd() throws IOException {
        parsesTo("f(2) + 1", new Addition(call("f", c(2)), c(1)));
    }
    @Test void callLeftOfMul() throws IOException {
        parsesTo("f(2) * 3", new Multiplication(call("f", c(2)), c(3)));
    }
    @Test void callRightOfMul() throws IOException {
        parsesTo("3 * f(x)", new Multiplication(c(3), call("f", x)));
    }
    @Test void callPrecedence() throws IOException {
        parsesTo("1 + 2 * f(x)", new Addition(c(1), new Multiplication(c(2), call("f", x))));
    }
    @Test void callPlusCall() throws IOException {
        parsesTo("f(1) + g(x)", new Addition(call("f", c(1)), call("g", x)));
    }
    @Test void callMinusCallSameFunction() throws IOException {
        parsesTo("f(1) - f(2)", new Subtraction(call("f", c(1)), call("f", c(2))));
    }
    @Test void negatedCall() throws IOException {
        parsesTo("-f(2)", new Negation(call("f", c(2))));
    }
    @Test void callInParens() throws IOException {
        parsesTo("(f(2))", call("f", c(2)));
    }
    @Test void callInParensTimes() throws IOException {
        parsesTo("(f(2) + 1) * x", new Multiplication(new Addition(call("f", c(2)), c(1)), x));
    }
    @Test void callInScope() throws IOException {
        parsesTo("{f(2)}", new Scope(call("f", c(2))));
    }
    @Test void callNoSpacesInExpression() throws IOException {
        parsesTo("1+f(2)*x", new Addition(c(1), new Multiplication(call("f", c(2)), x)));
    }
    // A variable followed by an operator and a paren is NOT a call
    @Test void variableTimesParens() throws IOException {
        parsesTo("f * (2)", new Multiplication(new Variable("f"), c(2)));
    }

    // ---- Calls and assignment (value = variable) ----
    @Test void assignCallResult() throws IOException {
        parsesTo("f(2) = y", new Assignment(call("f", c(2)), y));
    }
    @Test void assignCallWithTwoArgs() throws IOException {
        parsesTo("f(1, x) = y", new Assignment(call("f", c(1), x), y));
    }
    @Test void assignCallExpression() throws IOException {
        parsesTo("1 + f(2) = y", new Assignment(new Addition(c(1), call("f", c(2))), y));
    }
    @Test void chainedAssignCall() throws IOException {
        parsesTo("f(2) = x = y", new Assignment(new Assignment(call("f", c(2)), x), y));
    }
    @Test void assignInParensThenCall() throws IOException {
        parsesTo("(1 = x) + f(x)", new Addition(new Assignment(c(1), x), call("f", x)));
    }

    // ---- Bad calls ----
    @Test void callMissingCloseParen()     { fails("f(2"); }
    @Test void callMissingCloseParenTwo()  { fails("f(2, x"); }
    @Test void callOnlyOpenParen()         { fails("f("); }
    @Test void callTrailingComma()         { fails("f(2,)"); }
    @Test void callLeadingComma()          { fails("f(,2)"); }
    @Test void callDoubleComma()           { fails("f(1,,2)"); }
    @Test void callOnlyComma()             { fails("f(,)"); }
    @Test void callMissingComma()          { fails("f(1 2)"); }
    @Test void callExtraCloseParen()       { fails("f(2))"); }
    @Test void callClosedByBrace()         { fails("f(2}"); }
    @Test void callExpressionArg()         { fails("f(1 + 2)"); }
    @Test void callExpressionArgSecond()   { fails("f(1 + 2, x)"); }
    @Test void callNegatedArg()            { fails("f(-x)"); }
    @Test void callNestedCallArg()         { fails("f(g(2))"); }
    @Test void callAssignmentArg()         { fails("f(1 = x)"); }
    @Test void callDanglingOperatorAfter() { fails("f(2) +"); }
    @Test void assignToCall()              { fails("1 = f(x)"); }
    @Test void assignCallToNumber()        { fails("f(2) = 3"); }
    @Test void callCommand()               { fails("Quit(2)"); }
}

