package org.example.pocketmath.engine;

import java.util.List;

/**
 * Recursive-descent parser. Grammar, lowest precedence first:
 *
 *   expression := term (("+" | "-") term)*
 *   term       := unary (("*" | "/" | "%") unary)*
 *   unary      := "-" unary | "+" unary | power
 *   power      := primary ("^" unary)?        (right-associative)
 *   primary    := NUMBER | "(" expression ")"
 *
 * so -2^2 = -(2^2) = -4 and 2^3^2 = 2^(3^2) = 512, matching mathematical
 * convention. Nesting depth is capped so hostile input cannot overflow the stack.
 */
public final class Parser {

    static final int MAX_DEPTH = 64;

    private final List<Token> tokens;
    private int index;
    private int depth;

    private Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public static Node parse(String input) throws EvaluationException {
        if (input == null || input.trim().length() == 0) {
            throw new EvaluationException(EvaluationException.Kind.EMPTY, -1, "Enter an expression");
        }
        Parser parser = new Parser(Lexer.tokenize(input));
        Node root = parser.expression();
        Token trailing = parser.peek();
        if (trailing.type == Token.Type.RIGHT_PAREN) {
            throw new EvaluationException(EvaluationException.Kind.UNEXPECTED_TOKEN, trailing.position,
                    "Unmatched ')'");
        }
        if (trailing.type != Token.Type.END) {
            throw new EvaluationException(EvaluationException.Kind.UNEXPECTED_TOKEN, trailing.position,
                    "Unexpected '" + trailing.text + "'");
        }
        return root;
    }

    private Node expression() throws EvaluationException {
        enter();
        Node left = term();
        while (peek().type == Token.Type.PLUS || peek().type == Token.Type.MINUS) {
            Token op = next();
            left = new Node.Binary(op.type == Token.Type.PLUS ? Operator.ADD : Operator.SUBTRACT, left, term(), op.position);
        }
        depth--;
        return left;
    }

    private Node term() throws EvaluationException {
        Node left = unary();
        while (true) {
            Token.Type type = peek().type;
            Operator operator;
            if (type == Token.Type.TIMES) {
                operator = Operator.MULTIPLY;
            } else if (type == Token.Type.DIVIDE) {
                operator = Operator.DIVIDE;
            } else if (type == Token.Type.MODULO) {
                operator = Operator.REMAINDER;
            } else {
                return left;
            }
            Token op = next();
            left = new Node.Binary(operator, left, unary(), op.position);
        }
    }

    private Node unary() throws EvaluationException {
        Token token = peek();
        if (token.type == Token.Type.MINUS || token.type == Token.Type.PLUS) {
            next();
            enter();
            Node operand = unary();
            depth--;
            return token.type == Token.Type.MINUS ? new Node.Negate(operand, token.position) : operand;
        }
        return power();
    }

    private Node power() throws EvaluationException {
        Node base = primary();
        if (peek().type == Token.Type.POWER) {
            Token op = next();
            enter();
            Node exponent = unary();
            depth--;
            return new Node.Binary(Operator.POWER, base, exponent, op.position);
        }
        return base;
    }

    private Node primary() throws EvaluationException {
        Token token = next();
        if (token.type == Token.Type.NUMBER) {
            return new Node.Literal(parseLiteral(token), token.position, token.text.length());
        }
        if (token.type == Token.Type.LEFT_PAREN) {
            Node inner = expression();
            Token closing = next();
            if (closing.type != Token.Type.RIGHT_PAREN) {
                throw new EvaluationException(EvaluationException.Kind.MISSING_CLOSING_PARENTHESIS, closing.position,
                        "Missing ')' for the '(' at position " + (token.position + 1));
            }
            inner.widen(token.position, closing.position + 1);
            return inner;
        }
        if (token.type == Token.Type.END) {
            throw new EvaluationException(EvaluationException.Kind.MISSING_OPERAND, token.position,
                    "The expression ends where a number was expected");
        }
        throw new EvaluationException(EvaluationException.Kind.UNEXPECTED_TOKEN, token.position,
                "Expected a number but found '" + token.text + "'");
    }

    private static long parseLiteral(Token token) throws EvaluationException {
        // Digit strings longer than 19 characters cannot fit; shorter ones are checked exactly.
        if (token.text.length() > 19) {
            throw tooLarge(token);
        }
        try {
            return Long.parseLong(token.text);
        } catch (NumberFormatException e) {
            throw tooLarge(token);
        }
    }

    private static EvaluationException tooLarge(Token token) {
        return new EvaluationException(EvaluationException.Kind.NUMBER_TOO_LARGE, token.position,
                "The number " + token.text + " is larger than " + Long.MAX_VALUE);
    }

    private void enter() throws EvaluationException {
        if (++depth > MAX_DEPTH) {
            throw new EvaluationException(EvaluationException.Kind.TOO_DEEP, peek().position,
                    "Expressions may nest at most " + MAX_DEPTH + " levels deep");
        }
    }

    private Token peek() {
        return tokens.get(index);
    }

    private Token next() {
        Token token = tokens.get(index);
        if (token.type != Token.Type.END) {
            index++;
        }
        return token;
    }
}
