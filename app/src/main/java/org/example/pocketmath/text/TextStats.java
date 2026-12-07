package org.example.pocketmath.text;

/**
 * Word, character and line counts that treat text the way a reader does:
 * characters are Unicode code points (an emoji counts once, not twice), and
 * words are runs of letters, digits and apostrophes.
 */
public final class TextStats {

    public final int words;
    public final int characters;
    public final int lines;

    private TextStats(int words, int characters, int lines) {
        this.words = words;
        this.characters = characters;
        this.lines = lines;
    }

    public static TextStats of(String text) {
        int words = 0;
        boolean inWord = false;
        int lines = text.length() == 0 ? 0 : 1;
        int i = 0;
        while (i < text.length()) {
            int codePoint = text.codePointAt(i);
            boolean wordCharacter = Character.isLetterOrDigit(codePoint) || codePoint == '\'' || codePoint == '’';
            if (wordCharacter && !inWord) {
                words++;
            }
            inWord = wordCharacter;
            if (codePoint == '\n') {
                lines++;
            }
            i += Character.charCount(codePoint);
        }
        return new TextStats(words, text.codePointCount(0, text.length()), lines);
    }
}
