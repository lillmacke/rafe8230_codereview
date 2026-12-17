package org.ioopm.calculator.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.ast.nodes.*;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * equals tests for FunctionCall, FunctionSequence and FunctionDeclaration.
 * hashCode is NOT tested, except in DeclarationLookup at the bottom: there, declarations
 * are stored and looked up by function NAME (a String key, like FunctionEnvironment), so
 * only String.hashCode is used. No node's hashCode is ever called.
 *
 * Intended semantics (structural equality):
 *   - FunctionCall: equal iff same name (case sensitive) and the same args, in the same
 *     order, compared with equals (not ==).
 *   - FunctionSequence: equal iff the same expressions in the same order.
 *   - FunctionDeclaration: equal iff the headers (name + params) are equal AND the
 *     bodies are equal.
 *   - Nodes of different classes are never equal, even if they print the same
 *     (a FunctionCall "f" is not the Variable "f"; a declaration is not its header).
 *   - equals(null) is false and never throws.
 *
 * Assumed API (only the helpers call/seq/decl touch it; adjust them if yours differs):
 *   - new FunctionCall(String name), addArg(SymbolicExpression)
 *   - new FunctionSequence(), add(SymbolicExpression)
 *   - new FunctionDeclaration(FunctionCall header, FunctionSequence body)
 *   - Leaf/binary nodes from inlupp3 with structural equals: Constant(double),
 *     Variable(String), Addition(lhs, rhs), Multiplication(lhs, rhs), Assignment(lhs, rhs).
 *   - The lookup tests use a local HashMap<String, FunctionDeclaration> standing in for
 *     FunctionEnvironment. To test your real one, replace store()/lookup() with its
 *     put/get methods.
 */
public class FunctionEqualsTests {

    // ---- Helpers ----

    private static FunctionCall call(String name, SymbolicExpression... args) {
        FunctionCall c = new FunctionCall(name);
        for (SymbolicExpression a : args) c.addArg(a);
        return c;
    }

    private static FunctionSequence seq(SymbolicExpression... lines) {
        FunctionSequence s = new FunctionSequence();
        for (SymbolicExpression l : lines) s.add(l);
        return s;
    }

    private static FunctionDeclaration decl(FunctionCall header, FunctionSequence body) {
        return new FunctionDeclaration(header, body);
    }

    private static Variable v(String name) { return new Variable(name); }
    private static Constant c(double value) { return new Constant(value); }

    /** function sum(x, y) = x + y */
    private static FunctionDeclaration sumDecl() {
        return decl(call("sum", v("x"), v("y")), seq(new Addition(v("x"), v("y"))));
    }

    /** Checks a.equals(b) and b.equals(a). */
    private static void assertEqualBothWays(Object a, Object b) {
        assertEquals(a, b);
        assertEquals(b, a);
    }

    /** Checks !a.equals(b) and !b.equals(a). */
    private static void assertNotEqualBothWays(Object a, Object b) {
        assertNotEquals(a, b);
        assertNotEquals(b, a);
    }

    // =====================================================================
    @Nested
    class FunctionCallEquals {

        @Test
        void reflexive() {
            FunctionCall f = call("f", c(1), v("x"));
            assertEquals(f, f);
        }

        @Test
        void sameNameNoArgs() {
            assertEqualBothWays(call("f"), call("f"));
        }

        @Test
        void sameNameSameConstantArgs() {
            assertEqualBothWays(call("f", c(1), c(2)), call("f", c(1), c(2)));
        }

        @Test
        void sameNameSameVariableArgs() {
            assertEqualBothWays(call("f", v("x"), v("y")), call("f", v("x"), v("y")));
        }

        @Test
        void argsComparedWithEqualsNotIdentity() {
            // Distinct but equal Variable objects
            Variable x1 = new Variable("x");
            Variable x2 = new Variable("x");
            assertNotSame(x1, x2);
            assertEqualBothWays(call("f", x1), call("f", x2));
        }

        @Test
        void differentName() {
            assertNotEqualBothWays(call("f", c(1)), call("g", c(1)));
        }

        @Test
        void nameIsCaseSensitive() {
            assertNotEqualBothWays(call("foo"), call("Foo"));
            assertNotEqualBothWays(call("foo"), call("FOO"));
        }

        @Test
        void nameIsPrefixOfOther() {
            assertNotEqualBothWays(call("f"), call("ff"));
        }

        @Test
        void differentArgValue() {
            assertNotEqualBothWays(call("f", c(1)), call("f", c(2)));
        }

        @Test
        void differentArgVariable() {
            assertNotEqualBothWays(call("f", v("x")), call("f", v("y")));
        }

        @Test
        void argOrderMatters() {
            assertNotEqualBothWays(call("f", v("x"), v("y")), call("f", v("y"), v("x")));
            assertNotEqualBothWays(call("f", c(1), c(2)), call("f", c(2), c(1)));
        }

        @Test
        void moreArgsNotEqual() {
            assertNotEqualBothWays(call("f", c(1)), call("f", c(1), c(2)));
        }

        @Test
        void noArgsVersusOneArg() {
            assertNotEqualBothWays(call("f"), call("f", c(1)));
        }

        @Test
        void sameArgsDifferentPrefix() {
            // [1, 2] vs [2]: same last element, different length
            assertNotEqualBothWays(call("f", c(1), c(2)), call("f", c(2)));
        }

        @Test
        void repeatedArgsEqual() {
            assertEqualBothWays(call("f", v("x"), v("x")), call("f", v("x"), v("x")));
        }

        @Test
        void repeatedArgVersusSingle() {
            assertNotEqualBothWays(call("f", v("x"), v("x")), call("f", v("x")));
        }

        @Test
        void repeatedArgVersusDistinct() {
            assertNotEqualBothWays(call("f", v("x"), v("x")), call("f", v("x"), v("y")));
        }

        @Test
        void constantArgVersusVariableArg() {
            assertNotEqualBothWays(call("f", c(1)), call("f", v("x")));
        }

        @Test
        void nestedExpressionArgsEqual() {
            assertEqualBothWays(
                call("f", new Addition(v("x"), c(1)), new Multiplication(c(2), v("y"))),
                call("f", new Addition(v("x"), c(1)), new Multiplication(c(2), v("y"))));
        }

        @Test
        void nestedExpressionArgsDiffer() {
            assertNotEqualBothWays(
                call("f", new Addition(v("x"), c(1))),
                call("f", new Addition(v("x"), c(2))));
            assertNotEqualBothWays(
                call("f", new Addition(v("x"), c(1))),
                call("f", new Multiplication(v("x"), c(1))));
        }

        @Test
        void nestedCallArgsEqual() {
            assertEqualBothWays(
                call("f", call("g", c(1)), v("x")),
                call("f", call("g", c(1)), v("x")));
        }

        @Test
        void nestedCallArgsDiffer() {
            assertNotEqualBothWays(call("f", call("g", c(1))), call("f", call("h", c(1))));
            assertNotEqualBothWays(call("f", call("g", c(1))), call("f", call("g", c(2))));
            assertNotEqualBothWays(call("f", call("g")), call("f", call("g", c(1))));
        }

        @Test
        void transitive() {
            FunctionCall a = call("f", v("x"), c(3));
            FunctionCall b = call("f", v("x"), c(3));
            FunctionCall d = call("f", v("x"), c(3));
            assertEquals(a, b);
            assertEquals(b, d);
            assertEquals(a, d);
        }

        @Test
        void consistentOverRepeatedCalls() {
            FunctionCall a = call("f", c(1));
            FunctionCall b = call("f", c(1));
            for (int i = 0; i < 3; i++) assertEquals(a, b);
        }

        @Test
        void notEqualToNull() {
            assertNotEquals(null, call("f"));
            assertFalse(call("f").equals(null));
            assertFalse(call("f", c(1)).equals(null));
        }

        @Test
        void notEqualToOtherTypes() {
            assertFalse(call("f").equals("f"));
            assertFalse(call("f").equals(42));
            assertFalse(call("f").equals(new Object()));
        }

        @Test
        void notEqualToVariableWithSameName() {
            assertNotEqualBothWays(call("f"), v("f"));
        }

        @Test
        void notEqualToDeclarationWithSameHeader() {
            FunctionCall header = call("f", v("x"));
            assertNotEqualBothWays(header, decl(call("f", v("x")), seq(v("x"))));
        }

        @Test
        void addingArgBreaksEquality() {
            FunctionCall a = call("f", c(1));
            FunctionCall b = call("f", c(1));
            assertEquals(a, b);
            b.addArg(c(2));
            assertNotEqualBothWays(a, b);
            a.addArg(c(2));
            assertEqualBothWays(a, b);
        }
    }

    // =====================================================================
    @Nested
    class FunctionSequenceEquals {

        @Test
        void reflexive() {
            FunctionSequence s = seq(v("x"), c(1));
            assertEquals(s, s);
        }

        @Test
        void emptySequencesEqual() {
            assertEqualBothWays(seq(), seq());
        }

        @Test
        void sameSingleLine() {
            assertEqualBothWays(seq(c(42)), seq(c(42)));
        }

        @Test
        void sameLines() {
            assertEqualBothWays(
                seq(new Assignment(c(1), v("a")), new Addition(v("a"), v("x"))),
                seq(new Assignment(c(1), v("a")), new Addition(v("a"), v("x"))));
        }

        @Test
        void linesComparedWithEqualsNotIdentity() {
            Addition a1 = new Addition(v("x"), c(1));
            Addition a2 = new Addition(v("x"), c(1));
            assertNotSame(a1, a2);
            assertEqualBothWays(seq(a1), seq(a2));
        }

        @Test
        void emptyVersusNonEmpty() {
            assertNotEqualBothWays(seq(), seq(c(1)));
        }

        @Test
        void differentLine() {
            assertNotEqualBothWays(seq(c(1)), seq(c(2)));
            assertNotEqualBothWays(seq(v("x")), seq(v("y")));
        }

        @Test
        void lineOrderMatters() {
            assertNotEqualBothWays(seq(v("x"), v("y")), seq(v("y"), v("x")));
        }

        @Test
        void extraLineNotEqual() {
            assertNotEqualBothWays(seq(v("x")), seq(v("x"), v("y")));
            assertNotEqualBothWays(seq(v("y")), seq(v("x"), v("y")));
        }

        @Test
        void repeatedLinesEqual() {
            assertEqualBothWays(seq(v("x"), v("x")), seq(v("x"), v("x")));
        }

        @Test
        void repeatedLineVersusSingle() {
            assertNotEqualBothWays(seq(v("x"), v("x")), seq(v("x")));
        }

        @Test
        void repeatedLineVersusDistinct() {
            assertNotEqualBothWays(seq(v("x"), v("x")), seq(v("x"), v("y")));
        }

        @Test
        void nestedExpressionsDiffer() {
            assertNotEqualBothWays(
                seq(new Addition(v("x"), new Multiplication(c(2), v("y")))),
                seq(new Addition(v("x"), new Multiplication(c(3), v("y")))));
        }

        @Test
        void linesWithCallsEqual() {
            assertEqualBothWays(
                seq(call("g", v("x")), new Addition(call("h"), c(1))),
                seq(call("g", v("x")), new Addition(call("h"), c(1))));
        }

        @Test
        void linesWithCallsDiffer() {
            assertNotEqualBothWays(seq(call("g", v("x"))), seq(call("g", v("y"))));
        }

        @Test
        void transitive() {
            FunctionSequence a = seq(v("x"), c(1));
            FunctionSequence b = seq(v("x"), c(1));
            FunctionSequence d = seq(v("x"), c(1));
            assertEquals(a, b);
            assertEquals(b, d);
            assertEquals(a, d);
        }

        @Test
        void notEqualToNull() {
            assertFalse(seq().equals(null));
            assertFalse(seq(c(1)).equals(null));
        }

        @Test
        void notEqualToOtherTypes() {
            assertFalse(seq().equals("[]"));
            assertFalse(seq(c(1)).equals(new Object()));
            assertFalse(seq(c(1)).equals(java.util.List.of(c(1))));
        }

        @Test
        void notEqualToSingleExpressionItContains() {
            assertNotEqualBothWays(seq(c(1)), c(1));
        }

        @Test
        void addingLineBreaksEquality() {
            FunctionSequence a = seq(c(1));
            FunctionSequence b = seq(c(1));
            b.add(c(2));
            assertNotEqualBothWays(a, b);
            a.add(c(2));
            assertEqualBothWays(a, b);
        }
    }

    // =====================================================================
    @Nested
    class FunctionDeclarationEquals {

        @Test
        void reflexive() {
            FunctionDeclaration d = sumDecl();
            assertEquals(d, d);
        }

        @Test
        void sameHeaderAndBody() {
            assertEqualBothWays(sumDecl(), sumDecl());
        }

        @Test
        void noParamsEmptyBody() {
            assertEqualBothWays(decl(call("f"), seq()), decl(call("f"), seq()));
        }

        @Test
        void noParamsSameBody() {
            assertEqualBothWays(decl(call("f"), seq(c(42))), decl(call("f"), seq(c(42))));
        }

        @Test
        void differentName() {
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(v("x"))),
                decl(call("g", v("x")), seq(v("x"))));
        }

        @Test
        void nameIsCaseSensitive() {
            assertNotEqualBothWays(
                decl(call("max", v("x")), seq(v("x"))),
                decl(call("Max", v("x")), seq(v("x"))));
        }

        @Test
        void differentParamName() {
            // Same shape, renamed parameter: still NOT equal (no alpha-equivalence)
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(v("x"))),
                decl(call("f", v("y")), seq(v("y"))));
        }

        @Test
        void paramOrderMatters() {
            assertNotEqualBothWays(
                decl(call("f", v("x"), v("y")), seq(new Addition(v("x"), v("y")))),
                decl(call("f", v("y"), v("x")), seq(new Addition(v("x"), v("y")))));
        }

        @Test
        void paramCountMatters() {
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(c(1))),
                decl(call("f", v("x"), v("y")), seq(c(1))));
            assertNotEqualBothWays(
                decl(call("f"), seq(c(1))),
                decl(call("f", v("x")), seq(c(1))));
        }

        @Test
        void repeatedParams() {
            assertEqualBothWays(
                decl(call("f", v("x"), v("x")), seq(v("x"))),
                decl(call("f", v("x"), v("x")), seq(v("x"))));
            assertNotEqualBothWays(
                decl(call("f", v("x"), v("x")), seq(v("x"))),
                decl(call("f", v("x")), seq(v("x"))));
        }

        @Test
        void sameHeaderDifferentBody() {
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(new Addition(v("x"), c(1)))),
                decl(call("f", v("x")), seq(new Addition(v("x"), c(2)))));
        }

        @Test
        void sameHeaderBodyLineOrderMatters() {
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(new Assignment(c(1), v("a")), v("x"))),
                decl(call("f", v("x")), seq(v("x"), new Assignment(c(1), v("a")))));
        }

        @Test
        void sameHeaderExtraBodyLine() {
            assertNotEqualBothWays(
                decl(call("f", v("x")), seq(v("x"))),
                decl(call("f", v("x")), seq(v("x"), v("x"))));
        }

        @Test
        void sameHeaderEmptyVersusNonEmptyBody() {
            assertNotEqualBothWays(decl(call("f"), seq()), decl(call("f"), seq(c(1))));
        }

        @Test
        void sameBodyDifferentHeader() {
            FunctionSequence body1 = seq(c(1));
            FunctionSequence body2 = seq(c(1));
            assertNotEqualBothWays(decl(call("f"), body1), decl(call("g"), body2));
        }

        @Test
        void sharedPartsStillEqual() {
            // Same header and body objects reused
            FunctionCall header = call("f", v("x"));
            FunctionSequence body = seq(v("x"));
            assertEqualBothWays(decl(header, body), decl(header, body));
        }

        @Test
        void nestedBodyEqual() {
            assertEqualBothWays(
                decl(call("f", v("x")),
                     seq(new Assignment(call("g", new Addition(v("x"), c(1))), v("a")),
                         new Multiplication(v("a"), v("a")))),
                decl(call("f", v("x")),
                     seq(new Assignment(call("g", new Addition(v("x"), c(1))), v("a")),
                         new Multiplication(v("a"), v("a")))));
        }

        @Test
        void nestedBodyDiffersDeepDown() {
            assertNotEqualBothWays(
                decl(call("f", v("x")),
                     seq(new Assignment(call("g", new Addition(v("x"), c(1))), v("a")), v("a"))),
                decl(call("f", v("x")),
                     seq(new Assignment(call("g", new Addition(v("x"), c(9))), v("a")), v("a"))));
        }

        @Test
        void transitive() {
            FunctionDeclaration a = sumDecl();
            FunctionDeclaration b = sumDecl();
            FunctionDeclaration d = sumDecl();
            assertEquals(a, b);
            assertEquals(b, d);
            assertEquals(a, d);
        }

        @Test
        void notEqualToNull() {
            assertFalse(sumDecl().equals(null));
        }

        @Test
        void notEqualToOtherTypes() {
            assertFalse(sumDecl().equals("sum"));
            assertFalse(sumDecl().equals(new Object()));
        }

        @Test
        void notEqualToItsHeader() {
            assertNotEqualBothWays(sumDecl(), call("sum", v("x"), v("y")));
        }

        @Test
        void notEqualToItsBody() {
            assertNotEqualBothWays(sumDecl(), seq(new Addition(v("x"), v("y"))));
        }
    }

    // =====================================================================
    /**
     * Storing a declaration under its name and looking it up again. Keys are Strings,
     * so this needs no hashCode on any node; only equals on the declaration found.
     */
    @Nested
    class DeclarationLookup {

        private final java.util.Map<String, FunctionDeclaration> functions = new java.util.HashMap<>();

        private void store(String name, FunctionDeclaration d) { functions.put(name, d); }
        private FunctionDeclaration lookup(String name) { return functions.get(name); }

        @Test
        void storedDeclarationFoundByName() {
            store("sum", sumDecl());
            assertEquals(sumDecl(), lookup("sum"));
        }

        @Test
        void lookupIsCaseSensitive() {
            store("sum", sumDecl());
            assertNull(lookup("Sum"));
        }

        @Test
        void unknownNameNotFound() {
            store("sum", sumDecl());
            assertNull(lookup("max"));
        }

        @Test
        void lookupWithNameBuiltAtRuntime() {
            // A different String object with the same contents finds the same entry
            store("sum", sumDecl());
            String name = new StringBuilder("su").append("m").toString();
            assertEquals(sumDecl(), lookup(name));
        }

        @Test
        void foundDeclarationIsTheRightOne() {
            FunctionDeclaration f = decl(call("f", v("x")), seq(new Addition(v("x"), c(1))));
            FunctionDeclaration g = decl(call("g", v("x")), seq(new Addition(v("x"), c(2))));
            store("f", f);
            store("g", g);
            assertEquals(f, lookup("f"));
            assertEquals(g, lookup("g"));
            assertNotEquals(f, lookup("g"));
        }

        @Test
        void redefinitionReplacesOldDeclaration() {
            FunctionDeclaration oldF = decl(call("f", v("x")), seq(v("x")));
            FunctionDeclaration newF = decl(call("f", v("x"), v("y")), seq(new Addition(v("x"), v("y"))));
            store("f", oldF);
            store("f", newF);
            assertEquals(newF, lookup("f"));
            assertNotEquals(oldF, lookup("f"));
            assertEquals(1, functions.size());
        }

        @Test
        void callFindsItsDeclarationByName() {
            // A call f(1, 2) and the declaration f(x, y) share only the name
            store("sum", sumDecl());
            FunctionCall callSite = call("sum", c(1), c(2));
            FunctionDeclaration found = lookup("sum");
            assertEquals(sumDecl(), found);
            assertNotEquals(callSite, found);
        }
    }
}
