package org.example;

public enum Operator {
    PLUS('+', 1),
    MINUS('-', 1),
    MUL('*', 2),
    DIV('/', 2);

    private final char symbol;
    private final int precedence;

    Operator(char symbol, int precedence) {
        this.symbol = symbol;
        this.precedence = precedence;
    }

    public int getPrecedence() {
        return precedence;
    }

    public static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    public static Operator fromChar(char c) {
        return switch (c) {
            case '+' -> PLUS;
            case '-' -> MINUS;
            case '*' -> MUL;
            case '/' -> DIV;
            default -> throw new IllegalArgumentException("Unknown operator: " + c);
        };
    }
}
