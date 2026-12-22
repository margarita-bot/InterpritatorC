package ru.nosova.kurs.kurs_interpritator.enums;

public enum EnumSpecialWords {
    INT(0, "int"),
    MAIN(1, "main"),
    RETURN(2, "return"),
    VOID(3, "void"),
    WHILE(4, "while"),
    LONG(5, "long"),
    NO_TYPE(6, "null"),
    IDENTIFIER(-1, ""),
    LITERAL(-1, "");

    private final int index;
    private final String value;

    EnumSpecialWords(int index, String value) {
        this.index = index;
        this.value = value;
    }

    public int getIndex() {
        return index;
    }

    public String getValue() {
        return value;
    }

    public static EnumSpecialWords fromString(String text) {
        for (EnumSpecialWords words : values()) {
            if (words.value.equals(text)) {
                return words;
            }
        }
        return null;
    }
}
