package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.parser.FunctionEnvironment;

public class FunctionEnvironmentTests {
    private final Variable x = new Variable("x");
    private final Variable y = new Variable("y");

    private FunctionCall call(String name, SymbolicExpression... args) {
        FunctionCall c = new FunctionCall(name);
        for (SymbolicExpression a : args) c.addArg(a);
        return c;
    }
    private FunctionDeclaration decl(String name, SymbolicExpression... params) {
        FunctionSequence s = new FunctionSequence();
        s.add(new Constant(1));
        return new FunctionDeclaration(call(name, params), s);
    }

    // Why: the basic contract. Store under the name, find under the name.
    @Test void storeAndFind() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration max = decl("max", x, y);
        env.put(max.getName(), max);
        assertSame(max, env.get("max"));
    }

    // Why: a call like max(5, 7) must find max(x, y). Lookup uses only the name, not the args.
    @Test void callFindsDeclarationByName() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration max = decl("max", x, y);
        env.put(max.getName(), max);
        FunctionCall c = call("max", new Constant(5), new Constant(7));
        assertSame(max, env.get(c.getName()));
    }

    // Why: no overloading. A second definition with the same name replaces the first,
    // even if it has a different number of params.
    @Test void redefineReplaces() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration f1 = decl("f", x);
        FunctionDeclaration f2 = decl("f", x, y);
        env.put(f1.getName(), f1);
        env.put(f2.getName(), f2);
        assertEquals(1, env.size());
        assertSame(f2, env.get("f"));
    }

    // Why: several different functions must live side by side.
    @Test void severalFunctions() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration max = decl("max", x, y);
        FunctionDeclaration sq = decl("sq", x);
        env.put(max.getName(), max);
        env.put(sq.getName(), sq);
        assertSame(max, env.get("max"));
        assertSame(sq, env.get("sq"));
    }

    // Why: calling an undefined function must be detectable (null), not crash.
    @Test void unknownFunctionIsNull() {
        assertNull(new FunctionEnvironment().get("nope"));
    }

    // Why: names are case-sensitive like variables, so Max and max are different.
    @Test void caseSensitive() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration max = decl("max", x, y);
        env.put(max.getName(), max);
        assertNull(env.get("Max"));
    }

    // Why: the arity check relies on comparing these two counts, so they must be reachable and correct.
    @Test void arityAvailableForCheck() {
        FunctionDeclaration max = decl("max", x, y);
        assertEquals(2, max.getParams().size());
        assertEquals(1, call("max", new Constant(5)).getArgs().size());
        assertEquals(3, call("max", new Constant(5), new Constant(7), new Constant(9)).getArgs().size());
    }

    // Why: zero-param functions are an edge case for both storage and the arity check.
    @Test void zeroParamFunction() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration f = decl("f");
        env.put(f.getName(), f);
        assertSame(f, env.get("f"));
        assertEquals(0, f.getParams().size());
    }

    // Why: Clear-style reset should empty all functions.
    @Test void clearRemovesAll() {
        FunctionEnvironment env = new FunctionEnvironment();
        FunctionDeclaration f = decl("f", x);
        env.put(f.getName(), f);
        env.clear();
        assertTrue(env.isEmpty());
    }
}