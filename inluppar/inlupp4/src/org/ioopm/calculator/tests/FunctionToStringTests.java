package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.*;
import org.ioopm.calculator.ast.nodes.leafs.*;

public class FunctionToStringTests {
    private final Constant a = new Constant(1);
    private final Constant b = new Constant(2);
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");

    private FunctionCall call(String name, SymbolicExpression... args) {
        FunctionCall c = new FunctionCall(name);
        for (SymbolicExpression arg : args) c.addArg(arg);
        return c;
    }

    private FunctionSequence seq(SymbolicExpression... lines) {
        FunctionSequence s = new FunctionSequence();
        for (SymbolicExpression l : lines) s.add(l);
        return s;
    }

    // FunctionCall
    @Test void callNoArgs()      { assertEquals("f()", call("f").toString()); }
    @Test void callOneArg()      { assertEquals("f(1.0)", call("f", a).toString()); }
    @Test void callTwoArgs()     { assertEquals("max(1.0, 2.0)", call("max", a, b).toString()); }
    @Test void callVariableArgs(){ assertEquals("max(x, y)", call("max", x, y).toString()); }
    @Test void callMixedArgs()   { assertEquals("max(x, 2.0)", call("max", x, b).toString()); }
    @Test void callInAddition()  { assertEquals("f(1.0) + 2.0", new Addition(call("f", a), b).toString()); }
    @Test void callAssigned()    { assertEquals("f(x) = y", new Assignment(call("f", x), y).toString()); }
    @Test void callInScope()     { assertEquals("{ f(x) }", new Scope(call("f", x)).toString()); }
    @Test void sinOfCall()       { assertEquals("Sin f(x)", new Sin(call("f", x)).toString()); }

    // Sequence
    @Test void sequenceOne()     { assertEquals("1.0", seq(a).toString()); }

    @Test
    void sequenceTwo() {
        assertEquals("1.0 = x\nx + 2.0", seq(new Assignment(a, x), new Addition(x, b)).toString());
    }

    // FunctionDeclaration
    @Test
    void declarationNoParams() {
        assertEquals("function f()\n    1.0\n  end",
                new FunctionDeclaration(call("f"), seq(a)).toString());
    }

    @Test
    void declarationOneParam() {
        assertEquals("function f(x)\n    x + 1.0\n  end",
                new FunctionDeclaration(call("f", x), seq(new Addition(x, a))).toString());
    }

    @Test
    void declarationMax() {
        assertEquals("function max(x, y)\n    if x < y { y } else { x }\n  end",
                new FunctionDeclaration(call("max", x, y),
                        seq(new Less(x, y, new Scope(y), new Scope(x)))).toString());
    }

    @Test
    void declarationMultiLine() {
        assertEquals("function f(x)\n    2.0 = y\n    x + y\n  end",
                new FunctionDeclaration(call("f", x),
                        seq(new Assignment(b, y), new Addition(x, y))).toString());
    }
}