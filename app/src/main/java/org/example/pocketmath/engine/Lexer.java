package org.example.pocketmath.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits an expression into tokens. Accepts the typographic symbols phone
 * keyboards often produce (×, ÷, −) as well as their ASCII forms.
 */
final class Lexer {

    static final int MAX_INPUT_LENGTH = 200;

    private Lexer() {
    }

    static List<Token> tokenize(String input) throws EvaluationException {
        if (input.length() > MAX_INPUT_LENGTH) {
            throw new EvaluationException(EvaluationException.Kind.TOO_LONG, -1,
                    "Expressions are limited to " + MAX_INPUT_LENGTH + " characters");
        }
        List<Token> tokens = new ArrayList<Token>();
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (c >= '0' && c <= '9') {
                int start = i;
                while (i < input.length() && input.charAt(i) >= '0' && input.charAt(i) <= '9') {
                    i++;
                }
                tokens.add(new Token(Token.Type.NUMBER, input.substring(start, i), start));
            } else {
                Token.Type type = operator(c);
                if (type == null) {
                    throw new EvaluationException(EvaluationException.Kind.UNEXPECTED_CHARACTER, i,
                            "Unexpected character '" + c + "'");
                }
                tokens.add(new Token(type, String.valueOf(c), i));
                i++;
            }
        }
        tokens.add(new Token(Token.Type.END, "", input.length()));
        return tokens;
    }

    private static Token.Type operator(char c) {
        switch (c) {
            case '+':
                return Token.Type.PLUS;
            case '-':
            case '−':
                return Token.Type.MINUS;
            case '*':
            case '×':
                return Token.Type.TIMES;
            case '/':
            case '÷':
                return Token.Type.DIVIDE;
            case '%':
                return Token.Type.MODULO;
            case '^':
                return Token.Type.POWER;
            case '(':
                return Token.Type.LEFT_PAREN;
            case ')':
                return Token.Type.RIGHT_PAREN;
            default:
                return null;
        }
    }
}
