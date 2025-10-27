package org.example;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Calculator {

    public int calculate(String expression) {
        validateInput(expression);
        String[] tokens = tokenize(expression);

        Deque<Integer> integers = new ArrayDeque<>();
        Deque<Operator> operators = new ArrayDeque<>();

        evaluateTokens(tokens, integers, operators);
        drainOperators(integers, operators);
        return isSingleInteger(integers);
    }

    /**
     * Validate input expression
     **/
    private void validateInput(String expression) {
        if (expression == null) {
            throw new IllegalArgumentException("expression is null");
        }

        if (expression.trim().isEmpty()) {
            throw new IllegalArgumentException("expression is empty");
        }
    }

    /**
     * Tokenize the input expression into number and operators
     * Supports with/without spaces
     */
    private String[] tokenize(String expression) {
        String string = expression.replaceAll("\\s+", "");
        List<String> output = new ArrayList<>();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < string.length(); i++) {
            char ch = string.charAt(i);

            if (Character.isDigit(ch)) {
                stringBuilder.append(ch);
            } else if (ch == '-' && (i == 0 || Operator.isOperator(string.charAt(i - 1)))) {
                stringBuilder.append(ch);
            } else if (Operator.isOperator(ch)) {
                if (stringBuilder.isEmpty()) {
                    throw new IllegalArgumentException("Unexpected operator at position " + i + ": " + ch);
                }
                output.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                output.add(String.valueOf(ch));
            } else {
                throw new IllegalArgumentException("Invalid character at position " + i + ": " + ch);
            }
        }

        if (!stringBuilder.isEmpty()) {
            output.add(stringBuilder.toString());
        }

        return output.toArray(new String[0]);
    }

    /**
     * Evaluate and update tokens
     */
    private void evaluateTokens(String[] tokens, Deque<Integer> integers, Deque<Operator> operators) {
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }

            if (isInteger(token)) {
                integers.push(Integer.parseInt(token));
            } else if (token.length() == 1 && Operator.isOperator(token.charAt(0))) {
                Operator operator = Operator.fromChar(token.charAt(0));
                processOperator(operator, integers, operators);
            } else {
                throw new IllegalArgumentException("Invalid token: " + token);
            }
        }
    }

    /**
     *
     * @param operator /+-*
     * @param integers numbers
     * @param operators
     */
    private void processOperator(Operator operator, Deque<Integer> integers, Deque<Operator> operators) {
        while (!operators.isEmpty() && operators.peek().getPrecedence() >= operator.getPrecedence()) {
            applyOne(integers, operators);
        }
        operators.push(operator);
    }

    private void drainOperators(Deque<Integer> integers, Deque<Operator> operators) {
        while (!operators.isEmpty()) {
            applyOne(integers, operators);
        }
    }

    private void applyOne(Deque<Integer> integers, Deque<Operator> operators) {
        if (integers.size() < 2) {
            throw new IllegalStateException("Not enough operands for operator '" + operators.peek() + "'");
        }

        int b = integers.pop();
        int a = integers.pop();
        Operator operator = operators.pop();

        int result = switch (operator) {
            case PLUS  -> a + b;
            case MINUS -> a - b;
            case MUL   -> a * b;
            case DIV   -> {
                if (b == 0) throw new ArithmeticException("Cannot divide by zero");
                yield a / b; // integer division, truncates toward zero
            }
        };

        integers.push(result);
    }

    /*--- helper functions ---*/
    private int isSingleInteger(Deque<Integer> integers) {
        if (integers.size() != 1) {
            throw new IllegalStateException("Invalid expression. Remaining integer values: " + integers);
        }

        return integers.pop();
    }

    private boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Quick manual test
    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        System.out.println(calculator.calculate("2 + 3"));           // 5
        System.out.println(calculator.calculate("-3 - -2 + 1"));       // 0
        System.out.println(calculator.calculate("3 * -2 + 6"));      // 0
        System.out.println(calculator.calculate("-5 + 10 / 2 * 3")); // 10
        System.out.println(calculator.calculate("8 / 3"));           // 2

        // No-space inputs:
        System.out.println(calculator.calculate("2+3"));             // 5
        System.out.println(calculator.calculate("3*2+1"));           // 7
        System.out.println(calculator.calculate("3*-2+6"));          // 0
        System.out.println(calculator.calculate("-5+10/2*3"));       // 10
    }
}
