package com.gler.assignment.util;

public class TextReplacementUtil {

    public static final char FIRST_CHAR_REPLACEMENT = '*';
    public static final char LAST_CHAR_REPLACEMENT = '$';

    private TextReplacementUtil() {
        // Utility class, no instantiation
    }

    public static String replaceFirstAndLastCharacters(String text) {
        if (text.length() < 2) {
            return text;
        }

        StringBuilder sb = new StringBuilder(text);
        sb.setCharAt(0, FIRST_CHAR_REPLACEMENT);
        sb.setCharAt(text.length() - 1, LAST_CHAR_REPLACEMENT);

        return sb.toString();
    }
}
