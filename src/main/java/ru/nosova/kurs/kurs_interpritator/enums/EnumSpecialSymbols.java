package ru.nosova.kurs.kurs_interpritator.enums;

public enum EnumSpecialSymbols {
    LEFT_BRACE(0, "("),
    RIGHT_BRACE(1, ")"),
    LEFT_PAREN(2, "{"),
    RIGHT_PAREN(3, "}"),

    PLUS(4, "+"),
    MINUS(5, "-"),
    MULTIPLY(6, "*"),
    DIVIDE(7, "/"),
    PERCENT(8, "%"),

    SEMICOLON(9, ";"),
    COMMA(10, ","),

    LESS(11, "<"),
    GREATER(12, ">"),
    ASSIGN(13, "="),
    NOT(14, "!"),
    AND(15, "&"),
    OR(16, "|"),

    PLUS_PLUS(17, "++"),
    LESS_EQUAL(18, "<="),
    GREATER_EQUAL(19, ">="),
    EQUAL_EQUAL(20, "=="),
    NOT_EQUAL(21, "!="),
    DOUBLE_AND(22, "&&"),
    DOUBLE_OR(23, "||"),
    SLASH(24, "//"),
    MINUS_MINUS(25, "--");


    private final int index;
    private final String value;

    EnumSpecialSymbols(int index, String value) {
        this.index = index;
        this.value = value;
    }

    public int getIndex() { return index; }
    public String getValue() { return value; }

    public static EnumSpecialSymbols fromString(String text) {
        for (EnumSpecialSymbols symbols : values()) {
            if (symbols.value.equals(text)) {
                return symbols;
            }
        }
        return null;
    }

}
