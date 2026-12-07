package org.example.pocketmath.engine;

/** A lexical token with its position in the original input. */
final class Token {

    enum Type { NUMBER, PLUS, MINUS, TIMES, DIVIDE, MODULO, POWER, LEFT_PAREN, RIGHT_PAREN, END }

    final Type type;
    final String text;
    final int position;

    Token(Type type, String text, int position) {
        this.type = type;
        this.text = text;
        this.position = position;
    }
}
