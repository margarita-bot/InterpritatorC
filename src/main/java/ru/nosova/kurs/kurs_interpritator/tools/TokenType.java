package ru.nosova.kurs.kurs_interpritator.tools;
import ru.nosova.kurs.kurs_interpritator.enums.EnumRules;
import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialSymbols;
import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialWords;

public class TokenType {
    public char type;
    public int index;
    public String znac;
    public Enum<?> token;

    public TokenType(char type, String znac, int index, EnumSpecialWords token) {
        this.type = type;
        this.index = index;
        this.znac = znac;
        this.token = token;
    }
    public TokenType(char type, String znac, int index, EnumSpecialSymbols token) {
        this.type = type;
        this.index = index;
        this.znac = znac;
        this.token = token;
    }

    public TokenType(char type, String znac, int index, EnumRules token) {
        this.type = type;
        this.index = index;
        this.znac = znac;
        this.token = token;
    }
    public TokenType(int index, EnumSpecialWords token){
        this.index = index;
        this.token = token;
    }
}
