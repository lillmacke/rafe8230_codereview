package org.ioopm.calculator;

import java.io.IOException;
import java.io.StreamTokenizer;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.util.stream.Stream;

import org.ioopm.calculator.ast.nodes.FunctionDeclaration;
import org.ioopm.calculator.ast.nodes.leafs.*;
import org.ioopm.calculator.ast.SymbolicExpression;
import org.ioopm.calculator.parser.CalculatorParser;
import org.ioopm.calculator.parser.Environment;
import org.ioopm.calculator.parser.IllegalExpressionException;
import org.ioopm.calculator.parser.SyntaxErrorException;
import org.ioopm.calculator.visitor.EvaluationVisitor;
import org.ioopm.calculator.visitor.FunctionChecker;
import org.ioopm.calculator.visitor.NamedConstantChecker;
import org.ioopm.calculator.visitor.ReassignmentChecker;

public class Calculator {
    private int expressions;
    private int successfull;
    private int fullyEvaluated;

    private static boolean parseFunction; 

    Calculator() {
        this.expressions = 0;
        this.successfull = 0;
        this.fullyEvaluated = 0;
    }

    private static boolean checker(SymbolicExpression topLevel, Calculator calc) {

        // Check if named constatns is being renamed
        NamedConstantChecker namedChecker = new NamedConstantChecker();
        if (!namedChecker.check(topLevel)) {
            System.err.println("Error, assignments to named constants:");
            for (Assignment a : namedChecker.getIllegAssignments()) {
                System.err.println("    " + a);
            }
            calc.expressions++;
            return false;
        }

        ReassignmentChecker rechecker = new ReassignmentChecker();
        if (!rechecker.check(topLevel)) {
            System.err.println("Error, reassignment to variables:");
            for (Assignment a : rechecker.getReassignments()) {
                System.err.println("    " + a);
            }
            calc.expressions++;
            return false;
        }

        return true;

    }


    public static void main(String[] args) throws IOException {

        parseFunction = false;
        boolean quit = true;
        final CalculatorParser p = new CalculatorParser();
        Environment env = new Environment();
        Calculator calc = new Calculator();
        Variable ans = new Variable("ans");
        Scanner sc = new Scanner(System.in); 

        final EvaluationVisitor evaluation = new EvaluationVisitor(); 
        while (quit) {
            final Environment backup = new Environment();
            backup.putAll(env);

            System.out.print("? ");

            if (!(sc.hasNextLine())) { // Added for scanner
                break;  
            }
            String input = sc.nextLine(); 
            
            try {
                final SymbolicExpression topLevel = p.parse(input, env);

                if (topLevel instanceof FunctionDeclaration) {
                    FunctionDeclaration fd = (FunctionDeclaration) topLevel;
                    boolean getSequence = true; 
                    while (getSequence) {
                        System.out.print("   ~ ");
                        String sequence = sc.nextLine(); 
                        if (sequence.equals("end")) {
                            getSequence = false;
                            break;
                        }
                        try {
                            final SymbolicExpression sq = p.parse(sequence, backup);
                            if (!checker(topLevel, calc)) {
                                continue; 
                            }
                            fd.addSequence(sq);
                        } catch (IllegalArgumentException | IllegalExpressionException | SyntaxErrorException e) {
                            env = backup;
                            System.out.println(e);
                        }
                    } 
                }

                if (!checker(topLevel, calc)) {
                    continue; 
                }

                // check if we have some command
                if (topLevel.isCommand()) {
                    if (topLevel instanceof Quit) {
                        quit = false;
                        System.out.println(calc.expressions);
                        System.out.println(calc.successfull);
                        System.out.println(calc.fullyEvaluated);
                        break;
                    }
                    if (topLevel instanceof Clear) {
                        env.clear();
                    }
                    if (topLevel instanceof Vars) {
                        System.out.println(env); 
                    }
                // Calculate the expression
                } else {
                    calc.expressions++;
                    final SymbolicExpression evaluationResult = evaluation.evaluate(topLevel, env); 
                    System.out.println(evaluationResult);
                    calc.successfull++;

                    if (evaluationResult.isConstant()) {
                        calc.fullyEvaluated++;
                        env.put(ans, evaluationResult);
                    }
                }
            } catch (IllegalArgumentException | IllegalExpressionException | SyntaxErrorException s) {
                env = backup;
                System.out.println(s.getMessage()); 
            }

        }
    }
}
